import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';

import { CategoryService } from '../../../products/services/category.service';
import { Category } from '../../../../core/models/catalog.models';

@Component({
  selector: 'app-admin-categories',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatTableModule
  ],
  templateUrl: './admin-categories.html',
  styleUrl: './admin-categories.scss',
})
export class AdminCategories implements OnInit {
  categories: Category[] = [];
  categoryForm: FormGroup;
  editingId: number | null = null;
  loading = true;
  saving = false;
  errorMessage = '';
  displayedColumns = ['name', 'description', 'actions'];

  constructor(
    private fb: FormBuilder,
    private categoryService: CategoryService
  ) {
    this.categoryForm = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(2)]],
      description: ['']
    });
  }

  ngOnInit(): void {
    this.loadCategories();
  }

  loadCategories(): void {
    this.loading = true;
    this.categoryService.getCategories().subscribe({
      next: (categories) => {
        this.categories = categories;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Não foi possível carregar as categorias.';
        this.loading = false;
      }
    });
  }

  startEdit(category: Category): void {
    this.editingId = category.id;
    this.categoryForm.patchValue({
      name: category.name,
      description: category.description ?? ''
    });
    this.errorMessage = '';
  }

  cancelEdit(): void {
    this.editingId = null;
    this.categoryForm.reset();
  }

  save(): void {
    if (this.categoryForm.invalid) {
      this.categoryForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    this.errorMessage = '';

    const payload = this.categoryForm.value;
    const request = this.editingId !== null
      ? this.categoryService.updateCategory(this.editingId, payload)
      : this.categoryService.createCategory(payload);

    request.subscribe({
      next: () => {
        this.editingId = null;
        this.categoryForm.reset();
        this.saving = false;
        this.loadCategories();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Erro ao salvar categoria.';
        this.saving = false;
      }
    });
  }

  deleteCategory(id: number): void {
    if (!confirm('Excluir esta categoria?')) return;
    this.categoryService.deleteCategory(id).subscribe({
      next: () => this.loadCategories(),
      error: () => {
        this.errorMessage = 'Não foi possível excluir a categoria.';
      }
    });
  }
}
