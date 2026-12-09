import { describe, it, expect } from 'vitest'
// Imports the real module used by src/script.ts, not a copy of the logic.
import { processLyricsText } from '../src/parser'

describe('processLyricsText', () => {
  it('trims lines, drops blank lines, and preserves case and order', () => {
    const input = [
      '  Zebra crossing  ',   // surrounding spaces are trimmed
      '',                     // empty line is dropped
      ' \t ',                 // whitespace-only line is dropped
      'apple Pie\r',          // CRLF line ending is trimmed away
      'MIDDLE line',          // case is untouched
      '',
    ].join('\n')

    // Not sorted and not case-folded: input order and capitalization survive.
    expect(processLyricsText(input)).toEqual([
      'Zebra crossing',
      'apple Pie',
      'MIDDLE line',
    ])
  })
})
