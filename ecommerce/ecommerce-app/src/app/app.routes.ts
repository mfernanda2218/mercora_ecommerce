import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/auth/pages/login/login').then(m => m.LoginComponent)
  },
  {
    path: 'products',
    loadComponent: () => import('./features/products/pages/product-list/product-list').then(m => m.ProductList)
  },
  {
    path: 'products/:id',
    loadComponent: () => import('./features/products/pages/product-detail/product-detail').then(m => m.ProductDetail)
  },
  {
    path: 'cart',
    loadComponent: () => import('./features/cart/pages/cart/cart').then(m => m.CartComponent)
  },
  {
    path: 'checkout',
    canActivate: [authGuard],
    children: [
      {
        path: 'address',
        loadComponent: () => import('./features/checkout/pages/checkout-address/checkout-address').then(m => m.CheckoutAddress)
      },
      {
        path: 'shipping',
        loadComponent: () => import('./features/checkout/pages/checkout-shipping/checkout-shipping').then(m => m.CheckoutShipping)
      },
      {
        path: 'review',
        loadComponent: () => import('./features/checkout/pages/checkout-review/checkout-review').then(m => m.CheckoutReview)
      },
      {
        path: 'payment',
        loadComponent: () => import('./features/checkout/pages/checkout-payment/checkout-payment').then(m => m.CheckoutPayment)
      },
      {
        path: '',
        redirectTo: 'address',
        pathMatch: 'full'
      }
    ]
  },
  {
    path: 'account',
    canActivate: [authGuard],
    loadComponent: () => import('./features/account/pages/account-layout/account-layout').then(m => m.AccountLayout),
    children: [
      {
        path: '',
        loadComponent: () => import('./features/account/pages/account-dashboard/account-dashboard').then(m => m.AccountDashboard)
      },
      {
        path: 'profile',
        loadComponent: () => import('./features/account/pages/account-profile/account-profile').then(m => m.AccountProfile)
      },
      {
        path: 'addresses',
        loadComponent: () => import('./features/account/pages/account-addresses/account-addresses').then(m => m.AccountAddresses)
      },
      {
        path: 'orders',
        loadComponent: () => import('./features/orders/pages/order-list/order-list').then(m => m.OrderList)
      },
      {
        path: 'orders/:id',
        loadComponent: () => import('./features/orders/pages/order-detail/order-detail').then(m => m.OrderDetail)
      }
    ]
  },
  {
    path: 'orders',
    redirectTo: '/account/orders',
    pathMatch: 'full'
  },
  {
    path: 'admin/products',
    loadComponent: () => import('./features/admin/pages/admin-product-list/admin-product-list').then(m => m.AdminProductList)
  },
  {
    path: 'admin/products/new',
    loadComponent: () => import('./features/admin/pages/admin-product-form/admin-product-form').then(m => m.AdminProductForm)
  },
  {
    path: '',
    redirectTo: '/products',
    pathMatch: 'full'
  }
];
