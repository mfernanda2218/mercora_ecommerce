import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';

import { ProductService } from '../../../products/services/product.service';
import { CategoryService } from '../../../products/services/category.service';
import { Category, Product } from '../../../../core/models/catalog.models';

@Component({
  selector: 'app-admin-product-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule
  ],
  templateUrl: './admin-product-form.html',
  styleUrl: './admin-product-form.scss',
})
export class AdminProductForm implements OnInit {
  productForm: FormGroup;
  categories: Category[] = [];
  productId: string | null = null;
  loading = false;
  saving = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private productService: ProductService,
    private categoryService: CategoryService
  ) {
    this.productForm = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(3)]],
      description: ['', Validators.required],
      price: [0, [Validators.required, Validators.min(0)]],
      stock: [0, [Validators.required, Validators.min(0)]],
      active: [true],
      categoryId: [null, Validators.required]
    });
  }

  ngOnInit(): void {
    this.productId = this.route.snapshot.paramMap.get('id');

    this.categoryService.getCategories().subscribe({
      next: (categories) => this.categories = categories,
      error: () => {}
    });

    if (this.productId) {
      this.loading = true;
      this.productService.getProductById(this.productId).subscribe({
        next: (product) => {
          this.productForm.patchValue({
            name: product.name,
            description: product.description,
            price: product.price,
            stock: product.stock,
            active: product.active,
            categoryId: product.category?.id
          });
          this.loading = false;
        },
        error: () => {
          this.errorMessage = 'Não foi possível carregar o produto.';
          this.loading = false;
        }
      });
    }
  }

  get isEditing(): boolean {
    return this.productId !== null;
  }

  save(): void {
    if (this.productForm.invalid) {
      this.productForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    const value = this.productForm.value;
    const payload: Partial<Product> = {
      name: value.name,
      description: value.description,
      price: value.price,
      stock: value.stock,
      active: value.active,
      category: { id: value.categoryId } as Category
    };

    const request = this.isEditing
      ? this.productService.updateProduct(this.productId!, payload)
      : this.productService.createProduct(payload);

    request.subscribe({
      next: () => this.router.navigate(['/admin/products']),
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Erro ao salvar produto.';
        this.saving = false;
      }
    });
  }
}
