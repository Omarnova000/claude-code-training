import { describe, it, expect, vi } from 'vitest'

import { File as NodeFile } from 'node:buffer'
import { processLyricsFile } from '../src/parse'

// jsdom's File has no .text() (browsers do), so use Node's File, which does,
// and run it through the real processLyricsFile.
async function mockProcessLyricsFile(content: string): Promise<string[]> {
  const file = new NodeFile([content], 'lyrics.txt', { type: 'text/plain' })
  return processLyricsFile(file as unknown as File)
}

describe('Lyrics Processing Functions', () => {
  it('should process text files correctly', async () => {
    const testLyrics = 'Line 1\nLine 2\n\nLine 3';
    const expected = ['Line 1', 'Line 2', 'Line 3'];
    
    const result = await mockProcessLyricsFile(testLyrics);
    expect(result).toEqual(expected);
  });
  
  it('should handle empty lines', async () => {
    const testLyrics = '\n\nLine 1\n\nLine 2\n\n';
    const expected = ['Line 1', 'Line 2'];
    
    const result = await mockProcessLyricsFile(testLyrics);
    expect(result).toEqual(expected);
  });
  
  it('should trim whitespace from lines', async () => {
    const testLyrics = '   Line 1   \n  Line 2\t  \n Line 3';
    const expected = ['Line 1', 'Line 2', 'Line 3'];
    
    const result = await mockProcessLyricsFile(testLyrics);
    expect(result).toEqual(expected);
  });
});