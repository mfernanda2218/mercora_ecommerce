import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';

import { ProductService } from '../../../products/services/product.service';
import { CategoryService } from '../../../products/services/category.service';
import { ProductCardComponent } from '../../../../shared/components/product-card/product-card';
import { Product, Category } from '../../../../core/models/catalog.models';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterModule, MatButtonModule, ProductCardComponent],
  templateUrl: './home.html',
  styleUrls: ['./home.scss']
})
export class Home implements OnInit {
  latestProducts: Product[] = [];
  recommendedProducts: Product[] = [];
  categories: Category[] = [];

  constructor(
    private productService: ProductService,
    private categoryService: CategoryService
  ) {}

  ngOnInit(): void {
    this.productService.getLatestProducts().subscribe(res => this.latestProducts = res);
    this.productService.getRecommendedProducts().subscribe(res => this.recommendedProducts = res);
    this.categoryService.getCategories().subscribe(res => this.categories = res);
  }
}
