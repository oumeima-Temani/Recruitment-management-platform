import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DemandesExpertComponent } from './demandes-expert.component';

describe('DemandesExpertComponent', () => {
  let component: DemandesExpertComponent;
  let fixture: ComponentFixture<DemandesExpertComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DemandesExpertComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DemandesExpertComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
