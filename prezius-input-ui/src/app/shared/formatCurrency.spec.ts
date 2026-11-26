import { formatCurrency } from './formatCurrency';

describe('formatCurrency', (): void => {
  it.each([
    [15, 'CHF 15.00'],
    [0.5, 'CHF 0.50'],
    [10.34, 'CHF 10.34'],
    [15675.3, 'CHF 15675.30']
  ])('when amount then return formatted currency string', (amount: number, expected: string) => {
    expect(formatCurrency(amount)).toEqual(expected);
  });

  it('when amount is zero, then return dash', (): void => {
    expect(formatCurrency(0)).toEqual('-');
  });
});
