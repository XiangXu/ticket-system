import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { StatusPage } from './status-page';

describe('StatusPage', () => {
  function setup() {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(StatusPage);
    const request = TestBed.inject(HttpTestingController).expectOne('/api/health');
    const states = async () => {
      await fixture.whenStable();
      return [...fixture.nativeElement.querySelectorAll('dd')].map((el) => el.textContent);
    };
    return { request, states };
  }

  it('shows both services as up', async () => {
    const { request, states } = setup();
    request.flush({ status: 'UP', database: 'UP' });
    expect(await states()).toEqual(['正常', '正常']);
  });

  it('separates a database outage from a backend outage', async () => {
    const { request, states } = setup();
    request.flush({ status: 'UP', database: 'DOWN' }, { status: 503, statusText: 'Unavailable' });
    expect(await states()).toEqual(['正常', '不可用']);
  });

  it('reports the backend as down when it cannot be reached', async () => {
    const { request, states } = setup();
    request.flush('Bad gateway', { status: 502, statusText: 'Bad Gateway' });
    expect(await states()).toEqual(['不可用', '未知']);
  });
});
