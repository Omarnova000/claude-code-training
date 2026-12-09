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

/**
 * Read an uploaded lyrics file and parse it with processLyricsText, so
 * uploaded files and fetched text always produce the same lines.
 */
export async function processLyricsFile(file: File): Promise<string[]> {
    return processLyricsText(await file.text());
}
