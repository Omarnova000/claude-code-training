import { describe, it, expect } from 'vitest'
// Imports the real module used by src/script.ts, not a copy of the logic.
import { processLyricsText, processLyricsFile } from '../src/parser'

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

describe('processLyricsFile', () => {
  it('returns the same lines as processLyricsText for the same content', async () => {
    const content = '  Zebra crossing  \r\n\n apple Pie\nMIDDLE line\n'
    // processLyricsFile only calls file.text(), so a File-like object is enough.
    const file = { text: async () => content } as File

    const fromFile = await processLyricsFile(file)

    expect(fromFile).toEqual(['Zebra crossing', 'apple Pie', 'MIDDLE line'])
    expect(fromFile).toEqual(processLyricsText(content))
  })
})
