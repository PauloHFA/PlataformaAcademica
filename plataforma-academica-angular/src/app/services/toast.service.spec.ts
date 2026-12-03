import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { ToastMessage, ToastService } from './toast.service';

describe('ToastService', () => {
  let service: ToastService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ToastService);
    service.clear();
  });

  afterEach(() => {
    service.clear();
  });

  it('should emit and dismiss toast messages', () => {
    let latest: ToastMessage[] = [];
    const sub = service.toasts$.subscribe(list => (latest = list));

    const id = service.success('Salvo com sucesso!', 0);
    expect(latest.length).toBe(1);
    expect(latest[0].text).toBe('Salvo com sucesso!');
    expect(latest[0].type).toBe('success');

    service.dismiss(id);
    expect(latest.length).toBe(0);
    sub.unsubscribe();
  });

  it('should auto-dismiss after duration', fakeAsync(() => {
    let latest: ToastMessage[] = [];
    const sub = service.toasts$.subscribe(list => (latest = list));

    service.error('Falha de rede', 2000);
    expect(latest.length).toBe(1);

    tick(2000);
    expect(latest.length).toBe(0);
    sub.unsubscribe();
  }));
});
