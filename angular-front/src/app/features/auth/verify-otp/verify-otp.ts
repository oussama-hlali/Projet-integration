import { Component, inject, signal, OnDestroy } from '@angular/core';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { AuthService } from '../../../core/services/auth.service';
import { ThemeToggleComponent } from '../../../shared/components/theme-toggle.component';

@Component({
  selector: 'app-verify-otp',
  imports: [ReactiveFormsModule, ThemeToggleComponent],
  templateUrl: './verify-otp.html',
  styleUrl: '../login/login.scss',
})
export class VerifyOtp implements OnDestroy {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly formBuilder = inject(FormBuilder);

  readonly loading = signal(false);
  readonly resetting = signal(false);
  readonly error = signal<string | null>(null);
  readonly pendingEmail = signal(this.auth.pendingUser()?.email ?? '');
  readonly demoSecret = this.auth.pendingUser()?.totpSecret ?? '';
  readonly demoCode = signal<string>('------');

  private timer: ReturnType<typeof setInterval> | null = null;

  readonly form = this.formBuilder.nonNullable.group({
    code: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
  });

  constructor() {
    void this.refreshDemoCode();
    this.timer = setInterval(() => void this.refreshDemoCode(), 1000);
  }

  async refreshDemoCode(): Promise<void> {
    if (!this.demoSecret) {
      return;
    }
    this.demoCode.set(await this.auth.currentTotpCode(this.demoSecret));
  }

  async resetDemo(): Promise<void> {
    this.resetting.set(true);
    const ok = await this.auth.resetDemoMfa();
    this.resetting.set(false);

    if (!ok) {
      this.error.set('Unable to reset the demo enrolment. Please sign in again.');
      return;
    }

    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    await this.router.navigate(['/setup-2fa'], {
      queryParams: returnUrl ? { returnUrl } : {},
    });
  }

  async submit(): Promise<void> {
    this.error.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    const result = await this.auth.verifyOtp(this.form.getRawValue().code);
    this.loading.set(false);

    if (!result.ok) {
      switch (result.reason) {
        case 'rate-limited':
          this.error.set('Too many attempts. Please wait a moment and try again.');
          break;
        case 'service-unavailable':
          this.error.set('The sign-in service is unavailable right now. Please try again shortly.');
          break;
        default:
          this.error.set('Invalid or expired code. Try again.');
      }
      return;
    }

    await this.router.navigateByUrl(
      this.auth.postAuthDestination(this.route.snapshot.queryParamMap.get('returnUrl')),
    );
  }

  cancel(): void {
    const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
    this.auth.cancelPending();
    void this.router.navigate(['/login'], {
      queryParams: returnUrl ? { returnUrl } : {},
    });
  }

  ngOnDestroy(): void {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
  }
}
