import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { AccountProfile } from './account-profile';

describe('AccountProfile', () => {
  let component: AccountProfile;
  let fixture: ComponentFixture<AccountProfile>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AccountProfile],
      providers: [provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();

    fixture = TestBed.createComponent(AccountProfile);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
