export interface ResultatTest {
    id: number;
    score: number;
    dateTest: string; 
    candidature: {
      id: number;
      nomComplet: string;
      email: string;
    };
    test: {
      id: number;
      titre: string;
    };
    statut: 'REUSSI' | 'ECHOUE' | '—';
  }
  