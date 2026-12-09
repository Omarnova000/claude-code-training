/**
 * Turn raw lyrics text into the list of lines shown by the trainer:
 * split on newlines, trim each line, and drop lines that end up empty.
 * Order and letter case are left untouched.
 */
export function processLyricsText(text: string): string[] {
    return text
        .split('\n')
        .map(line => line.trim())
        .filter(line => line.length > 0);
}
