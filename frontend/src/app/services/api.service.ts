import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class ApiService {

  private http = inject(HttpClient);
  private baseUrl = '/api';

  getDashboard() {
    return this.http.get<any>(
      `${this.baseUrl}/dashboard`
    );
  }

  getClaims() {
    return this.http.get<any[]>(
      `${this.baseUrl}/claims`
    );
  }

  getClaim(id: number) {
    return this.http.get<any>(
      `${this.baseUrl}/claims/${id}`
    );
  }

  getClaimants() {
    return this.http.get<any[]>(
      `${this.baseUrl}/claimants`
    );
  }

  getOfficers() {
    return this.http.get<any[]>(
      `${this.baseUrl}/officers`
    );
  }

  submitClaim(data: any) {
    return this.http.post<any>(
      `${this.baseUrl}/claims`, data
    );
  }

  assignClaim(id: number, officerId: number) {
    return this.http.post<any>(
      `${this.baseUrl}/claims/${id}/assign`,
      { officerId }
    );
  }

  updateStatus(id: number, data: any) {
    return this.http.patch<any>(
      `${this.baseUrl}/claims/${id}/status`, data
    );
  }

  getInformationRequests(id: number) {
    return this.http.get<any[]>(
      `${this.baseUrl}/claims/${id}/information-requests`
    );
  }

  requestInformation(id: number, data: any) {
    return this.http.post<any>(
      `${this.baseUrl}/claims/${id}/information-requests`,
      data
    );
  }

  respondInformation(
    claimId: number,
    requestId: number,
    data: any
  ) {
    return this.http.post<any>(
      `${this.baseUrl}/claims/${claimId}/information-requests/${requestId}/respond`,
      data
    );
  }

  getEvents(id: number) {
    return this.http.get<any[]>(
      `${this.baseUrl}/claims/${id}/events`
    );
  }
}