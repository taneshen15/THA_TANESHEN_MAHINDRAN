import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from './services/api.service';

@Component({
  selector: 'app-root',
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {

  private api = inject(ApiService);
  private cdr = inject(ChangeDetectorRef);

  page = 'Dashboard';
  dashboard: any = null;
  claims: any[] = [];
  claimants: any[] = [];
  officers: any[] = [];
  events: any[] = [];
  informationRequests: any[] = [];

  selectedClaim: any = null;
  statusFilter = '';
  message = '';
  error = '';

  officerId: number | null = null;
  assessmentNotes = '';
  estimatedLiability: number | null = null;
  settlementAmount: number | null = null;
  decisionReason = '';
  question = '';
  response = '';

  form = {
    claimantId: null as number | null,
    type: 'MOTOR',
    incidentDate: '',
    description: '',
    claimedAmount: null as number | null
  };

  ngOnInit() {
    this.refresh();

    this.api.getClaimants().subscribe({
      next: data => {
        this.claimants = data;
        this.cdr.detectChanges();
      },
      error: e => this.handleError(e)
    });

    this.api.getOfficers().subscribe({
      next: data => {
        this.officers = data;
        this.cdr.detectChanges();
      },
      error: e => this.handleError(e)
    });
  }

  refresh() {
    this.api.getDashboard().subscribe({
      next: data => {
        this.dashboard = data;
        this.cdr.detectChanges();
      },
      error: e => this.handleError(e)
    });

    this.api.getClaims().subscribe({
      next: data => {
        this.claims = data;
        this.cdr.detectChanges();
      },
      error: e => this.handleError(e)
    });
  }

  navigate(page: string) {
    this.page = page;
    this.message = '';
    this.error = '';
    this.refresh();
  }

  get filteredClaims() {
    return this.claims.filter(c =>
      !this.statusFilter || c.status === this.statusFilter
    );
  }

  get availableOfficers() {
    return this.officers.filter(o =>
      o.market === this.selectedClaim?.market
    );
  }

  submitClaim() {
    this.api.submitClaim(this.form).subscribe({
      next: () => {
        this.navigate('All Claims');
        this.message = 'Claim submitted successfully.';
        this.form = {
          claimantId: null,
          type: 'MOTOR',
          incidentDate: '',
          description: '',
          claimedAmount: null
        };
        this.cdr.detectChanges();
      },
      error: e => this.handleError(e)
    });
  }

  openClaim(claim: any) {
    this.selectedClaim = claim;
    this.page = 'Claim Details';
    this.officerId = claim.officerId ?? null;
    this.assessmentNotes = claim.assessmentNotes ?? '';
    this.estimatedLiability = claim.estimatedLiability;
    this.settlementAmount = null;
    this.decisionReason = '';
    this.question = '';
    this.response = '';
    this.message = '';
    this.error = '';
    this.events = [];
    this.informationRequests = [];
    this.loadDetails();
  }

  loadDetails() {
    const id = this.selectedClaim.id;

    this.api.getClaim(id).subscribe({
      next: data => {
        if (this.selectedClaim?.id !== id) return;
        this.selectedClaim = data;
        this.officerId = data.officerId ?? this.officerId;
        this.cdr.detectChanges();
      },
      error: e => this.handleError(e)
    });

    this.api.getEvents(id).subscribe({
      next: data => {
        if (this.selectedClaim?.id !== id) return;
        this.events = data;
        this.cdr.detectChanges();
      },
      error: e => this.handleError(e)
    });

    this.api.getInformationRequests(id).subscribe({
      next: data => {
        if (this.selectedClaim?.id !== id) return;
        this.informationRequests = data;
        this.cdr.detectChanges();
      },
      error: e => this.handleError(e)
    });
  }

  assignClaim() {
    if (!this.officerId) {
      this.error = 'Please select an officer.';
      return;
    }

    this.api.assignClaim(
      this.selectedClaim.id,
      this.officerId
    ).subscribe({
      next: () => this.success('Claim assigned successfully.'),
      error: e => this.handleError(e)
    });
  }

  updateStatus(status: string) {
    this.api.updateStatus(this.selectedClaim.id, {
      officerId: this.officerId,
      status,
      assessmentNotes: this.assessmentNotes,
      estimatedLiability: this.estimatedLiability,
      settlementAmount: this.settlementAmount,
      decisionReason: this.decisionReason
    }).subscribe({
      next: () => this.success('Claim status updated.'),
      error: e => this.handleError(e)
    });
  }

  requestInformation() {
    this.api.requestInformation(this.selectedClaim.id, {
      officerId: this.officerId,
      question: this.question
    }).subscribe({
      next: () => {
        this.question = '';
        this.success('Information requested.');
      },
      error: e => this.handleError(e)
    });
  }

  respondInformation(requestId: number) {
    this.api.respondInformation(
      this.selectedClaim.id,
      requestId,
      {
        claimantId: this.selectedClaim.claimantId,
        response: this.response
      }
    ).subscribe({
      next: () => {
        this.response = '';
        this.success('Information submitted.');
      },
      error: e => this.handleError(e)
    });
  }

  success(message: string) {
    this.message = message;
    this.error = '';
    this.loadDetails();
    this.refresh();
    this.cdr.detectChanges();

    // Allow time for asynchronous Kafka processing.
    const id = this.selectedClaim.id;

    setTimeout(() => {
      if (this.selectedClaim?.id === id) {
        this.loadDetails();
      }
    }, 1200);
  }

  handleError(e: any) {
    this.message = '';
    this.error = e.error?.message ||
      'Request failed. Please check your input.';
    this.cdr.detectChanges();
  }

  currency(market: string) {
    return market === 'Singapore' ? 'SGD' : 'MYR';
  }
}