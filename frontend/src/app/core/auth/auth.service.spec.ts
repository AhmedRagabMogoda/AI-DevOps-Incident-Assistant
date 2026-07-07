import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('starts unauthenticated with no stored user', () => {
    expect(service.isAuthenticated()).toBeFalse();
  });

  it('stores tokens and marks the user authenticated after a successful login', () => {
    service.login({ email: 'test@example.com', password: 'password123' }).subscribe();

    const req = httpMock.expectOne(`${environment.apiBaseUrl}/auth/login`);
    expect(req.request.method).toBe('POST');

    req.flush({
      success: true,
      error: null,
      timestamp: new Date().toISOString(),
      data: {
        accessToken: 'access-token',
        refreshToken: 'refresh-token',
        tokenType: 'Bearer',
        expiresIn: 900,
        user: { id: '1', email: 'test@example.com', fullName: 'Test User', role: 'DEVOPS_ENGINEER' }
      }
    });

    expect(service.isAuthenticated()).toBeTrue();
    expect(service.getAccessToken()).toBe('access-token');
  });

  it('clears stored state on logout', () => {
    service.logout();
    expect(service.isAuthenticated()).toBeFalse();
    expect(service.getAccessToken()).toBeNull();
  });
});
