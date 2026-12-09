export interface Address {
  id: string;
  street: string;
  number: string;
  complement?: string;
  neighborhood: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
  createdAt?: string;
}

export interface AddressRequest {
  street: string;
  number: string;
  complement?: string;
  neighborhood: string;
  city: string;
  state: string;
  zipCode: string;
  country?: string;
}

export interface ShippingOption {
  code: string;
  name: string;
  description: string;
  estimatedDays: number;
  price: number;
}

export interface CheckoutItem {
  productId: string;
  productName: string;
  imageUrl?: string;
  unitPrice: number;
  quantity: number;
  availableStock: number;
  subtotal: number;
}

export interface CheckoutSummaryRequest {
  addressId: string;
  shippingMethod?: string;
}

export interface CheckoutSummaryResponse {
  cartId: string;
  items: CheckoutItem[];
  address: Address;
  selectedShipping: ShippingOption;
  subtotal: number;
  shippingCost: number;
  total: number;
}
