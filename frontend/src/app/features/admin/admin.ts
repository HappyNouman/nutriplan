import { Component, inject, OnInit, signal } from '@angular/core';
import { t, TranslatePipe } from '../../core/i18n/translate';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { errorMessage } from '../../core/http-errors';
import { MEAL_TYPE_LABELS, MealType } from '../plan/plan.models';
import { AdminMeal, MealRequest } from './admin.models';
import { AdminService } from './admin.service';

@Component({
  selector: 'app-admin',
  imports: [ReactiveFormsModule, TranslatePipe],
  templateUrl: './admin.html',
  styleUrl: './admin.css',
})
export class Admin implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly adminService = inject(AdminService);

  protected readonly typeLabels = MEAL_TYPE_LABELS;
  protected readonly mealTypes: MealType[] = ['BREAKFAST', 'LUNCH', 'DINNER', 'SNACK'];

  protected readonly meals = signal<AdminMeal[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly message = signal<string | null>(null);

  /** The meal being edited, or null when the form adds a NEW meal. */
  protected readonly editing = signal<AdminMeal | null>(null);

  // Same rules as the backend's MealRequest
  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    mealType: this.fb.control<MealType | null>(null, Validators.required),
    description: ['', Validators.maxLength(500)],
    calories: this.fb.control<number | null>(null, [Validators.required, Validators.min(50), Validators.max(1500)]),
    proteinG: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), Validators.max(200)]),
    carbsG: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), Validators.max(300)]),
    fatG: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), Validators.max(150)]),
  });

  ngOnInit(): void {
    this.load();
  }

  protected invalid(name: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[name];
    return control.invalid && control.touched;
  }

  /** "Edit" button: fill the form with this meal. */
  protected edit(meal: AdminMeal): void {
    this.editing.set(meal);
    this.message.set(null);
    this.form.setValue({
      name: meal.name,
      mealType: meal.mealType,
      description: meal.description ?? '',
      calories: meal.calories,
      proteinG: meal.proteinG,
      carbsG: meal.carbsG,
      fatG: meal.fatG,
    });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  protected cancelEdit(): void {
    this.editing.set(null);
    this.form.reset();
  }

  /** Save the form: add a new meal, or update the one being edited. */
  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const request = this.form.getRawValue() as MealRequest;
    const editing = this.editing();
    const call = editing ? this.adminService.update(editing.id, request) : this.adminService.create(request);

    this.saving.set(true);
    this.error.set(null);
    this.message.set(null);
    call.subscribe({
      next: (meal) => {
        this.message.set(t(editing ? 'admin.updated' : 'admin.added', { name: meal.name }));
        this.saving.set(false);
        this.cancelEdit();
        this.load();
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.saving.set(false);
      },
    });
  }

  /** "Disable" / "Enable" buttons. */
  protected setDisabled(meal: AdminMeal, disabled: boolean): void {
    const call = disabled ? this.adminService.disable(meal.id) : this.adminService.enable(meal.id);
    this.error.set(null);
    this.message.set(null);
    call.subscribe({
      next: () => {
        this.message.set(t(disabled ? 'admin.disabledMsg' : 'admin.enabledMsg', { name: meal.name }));
        this.load();
      },
      error: (err) => this.error.set(errorMessage(err)),
    });
  }

  private load(): void {
    this.adminService.list().subscribe({
      next: (meals) => {
        this.meals.set(meals);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }
}
