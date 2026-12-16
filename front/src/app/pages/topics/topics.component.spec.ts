import { TestBed } from '@angular/core/testing';

import { TopicsComponent } from './topics.component';

describe('TopicsComponent', () => {
  it('should create', () => {
    const fixture = TestBed.createComponent(TopicsComponent);
    fixture.detectChanges();

    expect(fixture.componentInstance).toBeTruthy();
  });
});
