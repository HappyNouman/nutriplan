import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { errorMessage } from '../../core/http-errors';
import { TranslatePipe } from '../../core/i18n/translate';
import { ProgressService, WeightEntry } from './progress.service';

/** One point of the chart, already in SVG coordinates. */
interface ChartPoint {
  x: number;
  y: number;
  entry: WeightEntry;
}

// Size of the chart drawing (the SVG scales to the page width)
const WIDTH = 600;
const HEIGHT = 220;
const PADDING = 36;

@Component({
  selector: 'app-progress',
  imports: [FormsModule, DatePipe, DecimalPipe, TranslatePipe],
  templateUrl: './progress.html',
  styleUrl: './progress.css',
})
export class Progress implements OnInit {
  private readonly progressService = inject(ProgressService);

  protected readonly width = WIDTH;
  protected readonly height = HEIGHT;
  protected readonly padding = PADDING;

  protected readonly entries = signal<WeightEntry[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly saved = signal(false);
  protected readonly error = signal<string | null>(null);
  protected weight: number | null = null;

  /** Lowest and highest weight shown on the chart (1 kg of space above and below). */
  protected readonly minKg = computed(() => Math.floor(Math.min(...this.weights()) - 1));
  protected readonly maxKg = computed(() => Math.ceil(Math.max(...this.weights()) + 1));

  /** Turns every weight into a point: weeks go left to right, heavier is higher. */
  protected readonly points = computed<ChartPoint[]>(() => {
    const list = this.entries();
    const min = this.minKg();
    const max = this.maxKg();
    const points: ChartPoint[] = [];
    for (let i = 0; i < list.length; i++) {
      const x = list.length === 1 ? WIDTH / 2 : PADDING + (i * (WIDTH - 2 * PADDING)) / (list.length - 1);
      const y = HEIGHT - PADDING - ((list[i].weightKg - min) * (HEIGHT - 2 * PADDING)) / (max - min);
      points.push({ x, y, entry: list[i] });
    }
    return points;
  });

  /** The "points" attribute of the SVG line, e.g. "36,120 300,90 564,80". */
  protected readonly line = computed(() => this.points().map((p) => `${p.x},${p.y}`).join(' '));

  /** Difference between the last and the first week, e.g. -1.5. */
  protected readonly change = computed(() => {
    const list = this.entries();
    return list.length < 2 ? 0 : list[list.length - 1].weightKg - list[0].weightKg;
  });

  ngOnInit(): void {
    this.progressService.history().subscribe({
      next: (list) => this.show(list),
      error: (err) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }

  protected save(): void {
    this.saved.set(false);
    this.error.set(null);
    if (this.weight === null || this.weight < 30 || this.weight > 300) {
      return;
    }
    this.saving.set(true);
    this.progressService.saveThisWeek(this.weight).subscribe({
      next: (list) => {
        this.show(list);
        this.saving.set(false);
        this.saved.set(true);
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.saving.set(false);
      },
    });
  }

  protected invalidWeight(): boolean {
    return this.weight !== null && (this.weight < 30 || this.weight > 300);
  }

  private show(list: WeightEntry[]): void {
    this.entries.set(list);
    this.loading.set(false);
    // Put the last saved weight in the input, so the user only changes it a little
    if (this.weight === null && list.length > 0) {
      this.weight = list[list.length - 1].weightKg;
    }
  }

  private weights(): number[] {
    return this.entries().map((e) => e.weightKg);
  }
}
