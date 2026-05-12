import os
import fitz  # PyMuPDF
import requests
from flask import Flask, request, jsonify

app = Flask(__name__)

# 1.Configuration générale
SPRING_BOOT_BASE_URL = "http://localhost:8080"  
THRESHOLD = 50.0  # Seuil %
PORT = 5051       # Port de Flask

# 2.extraire le texte d'un PDF :
def extract_text_from_pdf(pdf_path):
    """
    Ouvre le fichier PDF avec PyMuPDF,
    puis renvoie l'intégralité du texte sous forme d'une seule chaîne.
    """
    if not os.path.isfile(pdf_path):
        raise FileNotFoundError(f"Le fichier PDF n'existe pas : {pdf_path}")

    doc = fitz.open(pdf_path)
    all_text = []
    for page in doc:
        all_text.append(page.get_text())
    doc.close()
    return "\n".join(all_text)

# 3.récupérer l'offre depuis le back-end
def fetch_offre(offre_id):
    """
    Appelle l'API Spring Boot pour récupérer l'objet OffreEmploi JSON,
    renvoyé sous forme de dict Python. 
    Si l'appel échoue (statut ≠ 200),lève une exception ou renvoie None.
    """
    url = f"{SPRING_BOOT_BASE_URL}/api/offres/{offre_id}"
    resp = requests.get(url)
    if resp.status_code == 200:
        return resp.json()
    else:
        raise Exception(f"Impossible de récupérer l'offre (HTTP {resp.status_code})")

# 4.envoyer le score calculé au back-end
def update_candidature_score(candidature_id, score):
    """
    Envoie le score (float) calculé au back-end pour mettre à jour la candidature.
    """
    url = f"{SPRING_BOOT_BASE_URL}/api/candidatures/{candidature_id}/score"
    payload = { "score": score }
    headers = { "Content-Type": "application/json" }
    resp = requests.put(url, json=payload, headers=headers)
    if resp.status_code not in (200, 204):
        raise Exception(f"Erreur lors de la mise à jour du score (HTTP {resp.status_code})")

# 5.Fonction principale : calculer le score de matching 
def compute_matching_score(text_cv, liste_competences_offre):
    """
    Calcule le pourcentage de compétences de l'offre présentes dans le CV.
    - `text_cv` : chaîne de caractères complète du CV.
    - `liste_competences_offre` : liste de strings .
    
    => pour chaque compétence dans l'offre, on regarde si son mot-clé 
    est présent dans `text_cv` . 
    Le score = (nombre_de_compétences_trouvées / nombre_total_compétences) * 100.
    """
    if not liste_competences_offre:
        return 0.0
    
    text_lower = text_cv.lower()
    total = len(liste_competences_offre)
    matched = 0
    
    for comp in liste_competences_offre:
        comp_lower = comp.strip().lower()
        if comp_lower and comp_lower in text_lower:
            matched += 1

    score = (matched / total) * 100.0
    return round(score, 2)  # arrondi à deux décimales

# 6.Route Flask : endpoint pour lancer le matching sur une candidature donnée 
@app.route('/analyze', methods=['POST'])
def match_candidature():
    """
    Expose un endpoint POST /analyze qui attend un JSON avec :
    {
      "candidatureId": --- ,
      "offreId": --  ,
      "cvFilePath": "/chemin/---pdf"
    }
    → Renvoie un JSON
    → Si score >= THRESHOLD, matched = true ; sinon matched = false.
    """
    data = request.get_json()
    if not data:
        return jsonify({"error": "Requête JSON attendue"}), 400

    candidature_id = data.get("candidatureId")
    offre_id = data.get("offreId")
    cv_file_path = data.get("cvFilePath")

    # Vérifications basiques des paramètres reçus
    if candidature_id is None or offre_id is None or not cv_file_path:
        return jsonify({"error": "Missing fields : candidatureId, offreId et cvFilePath sont requis."}), 400

    try:
        # 1. Extraire le texte du PDF du CV
        texte_cv = extract_text_from_pdf(cv_file_path)

        # 2. Récupérer l'offre depuis Spring Boot
        offre = fetch_offre(offre_id)
        competences_offre = offre.get("competences", [])
        if not isinstance(competences_offre, list):
            competences_offre = []

        # 3. Calculer le score de matching
        score = compute_matching_score(texte_cv, competences_offre)
        matched = score >= THRESHOLD

        # 4. Mettre à jour la candidature dans Spring Boot 
        try:
            update_candidature_score(candidature_id, score)
        except Exception as e:
            # S'il y a un problème à la mise à jour, on continue quand même,
            # mais on signale un warning dans la console.
            print(f"Warning : impossible de mettre à jour le score en base → {e}")

        # 5. Retourner le résultat
        return jsonify({
            "candidatureId": candidature_id,
            "offreId": offre_id,
            "score": score,
            "matched": matched
        }), 200

    except FileNotFoundError as fnf:
        return jsonify({"error": str(fnf)}), 404
    except Exception as exc:
        # Pour tout autre erreur non anticipée
        return jsonify({"error": f"Erreur interne : {exc}"}), 500

# 7. Démarrage du serveur Flask 
if __name__ == '__main__':
    app.run(host='0.0.0.0', port=PORT)
