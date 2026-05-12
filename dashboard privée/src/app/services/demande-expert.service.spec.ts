import { TestBed } from '@angular/core/testing';

import { DemandeExpertService } from './demande-expert.service';

describe('DemandeExpertService', () => {
  let service: DemandeExpertService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(DemandeExpertService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
