import { describe, it, expect, vi } from 'vitest'

// Use the real processLyricsFile from src/. It only calls file.text(), so a
// minimal File-like object is enough to exercise it.
import { processLyricsFile } from '../src/parser'

function processFileContent(content: string): Promise<string[]> {
  return processLyricsFile({ text: async () => content } as File)
}

describe('Lyrics Processing Functions', () => {
  it('should process text files correctly', async () => {
    const testLyrics = 'Line 1\nLine 2\n\nLine 3';
    const expected = ['Line 1', 'Line 2', 'Line 3'];
    
    const result = await processFileContent(testLyrics);
    expect(result).toEqual(expected);
  });
  
  it('should handle empty lines', async () => {
    const testLyrics = '\n\nLine 1\n\nLine 2\n\n';
    const expected = ['Line 1', 'Line 2'];
    
    const result = await processFileContent(testLyrics);
    expect(result).toEqual(expected);
  });
  
  it('should trim whitespace from lines', async () => {
    const testLyrics = '   Line 1   \n  Line 2\t  \n Line 3';
    const expected = ['Line 1', 'Line 2', 'Line 3'];
    
    const result = await processFileContent(testLyrics);
    expect(result).toEqual(expected);
  });
});