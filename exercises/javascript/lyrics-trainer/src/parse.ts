/**
 * Split raw lyrics text into display lines: trim each line and drop blank ones.
 * Order and letter case are preserved.
 */
export function processLyricsText(text: string): string[] {
    return text
        .split('\n')
        .map(line => line.trim())
        .filter(line => line.length > 0);
}

/** Read an uploaded lyrics file and parse it with processLyricsText. */
export async function processLyricsFile(file: File): Promise<string[]> {
    return processLyricsText(await file.text());
}
