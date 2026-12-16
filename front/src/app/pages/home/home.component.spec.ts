import { TestBed } from '@angular/core/testing';

import { HomeComponent } from './home.component';

describe('HomeComponent', () => {
  it('should display the logo and the start button', () => {
    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();
    const page: HTMLElement = fixture.nativeElement;

    expect(page.querySelector('img')?.alt).toBe('logo');
    expect(page.querySelector('button')?.textContent).toContain('Commencer');
  });
});
