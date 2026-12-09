import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import {
  Address,
  CheckoutSummaryRequest,
  CheckoutSummaryResponse,
  ShippingOption
} from '../../../core/models/checkout.models';

export interface CheckoutState {
  selectedAddress: Address | null;
  selectedShipping: ShippingOption | null;
  summary: CheckoutSummaryResponse | null;
}

const INITIAL_STATE: CheckoutState = {
  selectedAddress: null,
  selectedShipping: null,
  summary: null
};

@Injectable({
  providedIn: 'root',
})
export class CheckoutService {
  private readonly apiUrl = '/api/checkout';
  private readonly storageKey = 'mercora_checkout_state';
  private stateSubject = new BehaviorSubject<CheckoutState>(this.loadState());

  state$ = this.stateSubject.asObservable();

  constructor(private http: HttpClient) {}

  getShippingOptions(addressId: string): Observable<ShippingOption[]> {
    const params = new HttpParams().set('addressId', addressId);
    return this.http.get<ShippingOption[]>(`${this.apiUrl}/shipping-options`, { params });
  }

  getSummary(request: CheckoutSummaryRequest): Observable<CheckoutSummaryResponse> {
    return this.http.post<CheckoutSummaryResponse>(`${this.apiUrl}/summary`, request).pipe(
      tap(summary => {
        this.updateState({
          selectedAddress: summary.address,
          selectedShipping: summary.selectedShipping,
          summary
        });
      })
    );
  }

  setSelectedAddress(address: Address): void {
    const current = this.stateSubject.value;
    const addressChanged = current.selectedAddress?.id !== address.id;
    this.updateState({
      selectedAddress: address,
      selectedShipping: addressChanged ? null : current.selectedShipping,
      summary: null
    });
  }

  setSelectedShipping(shipping: ShippingOption): void {
    const current = this.stateSubject.value;
    this.updateState({
      ...current,
      selectedShipping: shipping,
      summary: null
    });
  }

  getSnapshot(): CheckoutState {
    return this.stateSubject.value;
  }

  clearState(): void {
    sessionStorage.removeItem(this.storageKey);
    this.stateSubject.next({ ...INITIAL_STATE });
  }

  private updateState(nextState: CheckoutState): void {
    sessionStorage.setItem(this.storageKey, JSON.stringify(nextState));
    this.stateSubject.next(nextState);
  }

  private loadState(): CheckoutState {
    try {
      const raw = sessionStorage.getItem(this.storageKey);
      return raw ? { ...INITIAL_STATE, ...JSON.parse(raw) } : { ...INITIAL_STATE };
    } catch {
      return { ...INITIAL_STATE };
    }
  }
}
