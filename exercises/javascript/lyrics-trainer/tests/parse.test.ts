import { describe, it, expect } from 'vitest'
import { processLyricsText } from '../src/parse'

describe('processLyricsText (real module)', () => {
  it('trims lines, drops blank lines, and preserves case and order', () => {
    const input = '  Zebra crossing  \n\n\t\nalpha BETA\n   \n Gamma\t\n';

    expect(processLyricsText(input)).toEqual(['Zebra crossing', 'alpha BETA', 'Gamma'])
  })
})
