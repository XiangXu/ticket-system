import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';

type State = 'UP' | 'DOWN' | 'UNKNOWN';

@Component({
  selector: 'app-status-page',
  styleUrl: './status-page.css',
  templateUrl: './status-page.html',
})
export class StatusPage {
  private readonly http = inject(HttpClient);

  protected readonly loading = signal(false);
  protected readonly backend = signal<State>('UNKNOWN');
  protected readonly database = signal<State>('UNKNOWN');
  protected readonly labels: Record<State, string> = {
    UP: 'Up',
    DOWN: 'Unavailable',
    UNKNOWN: 'Unknown',
  };

  constructor() {
    this.check();
  }

  protected check(): void {
    this.loading.set(true);
    this.http.get<{ database: State }>('/api/health').subscribe({
      next: ({ database }) => this.show('UP', database),
      // Per the contract, a 503 with a database field means the backend is up and the database is unavailable
      error: ({ status, error }: HttpErrorResponse) =>
        status === 503 && error?.database
          ? this.show('UP', error.database)
          : this.show('DOWN', 'UNKNOWN'),
    });
  }

  private show(backend: State, database: State): void {
    this.backend.set(backend);
    this.database.set(database);
    this.loading.set(false);
  }
}
