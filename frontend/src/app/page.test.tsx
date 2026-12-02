import { render, screen } from '@testing-library/react';
import { expect, test } from 'vitest';
import Page from './page';

test('홈 화면에 제목이 보인다', () => {
  render(<Page />);
  expect(screen.getByRole('heading', { level: 1 })).toBeDefined();
});
