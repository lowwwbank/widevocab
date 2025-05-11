export const handlePlaySound = (word: string, lang: string) => {
    const utterance = new SpeechSynthesisUtterance(word);
    utterance.lang = lang;
    window.speechSynthesis.speak(utterance);
}

export const generateSpeechBase64 = (word: string, lang: string): Promise<string> => {
    return new Promise((resolve, reject) => {
        const synth = window.speechSynthesis;
        const utterance = new SpeechSynthesisUtterance(word);
        utterance.lang = lang;

        // Создаем AudioContext
        const audioContext = new AudioContext();
        const destination = audioContext.createMediaStreamDestination();

        // Создаём источник для звука, который будет воспроизводить синтезатор речи
        const oscillator = audioContext.createOscillator();
        oscillator.connect(destination);
        oscillator.start();

        // Слушаем события на MediaRecorder
        const mediaRecorder = new MediaRecorder(destination.stream);
        const chunks: BlobPart[] = [];

        mediaRecorder.ondataavailable = (event) => {
            if (event.data.size > 0) {
                chunks.push(event.data);
            }
        };

        mediaRecorder.onstop = () => {
            const blob = new Blob(chunks, { type: "audio/webm" });
            const reader = new FileReader();
            reader.onloadend = () => {
                const base64data = reader.result as string;
                resolve(base64data);
            };
            reader.onerror = (err) => {
                reject(err);
            };
            reader.readAsDataURL(blob);
        };

        mediaRecorder.start();

        // Говорим слово
        synth.speak(utterance);

        // Примерно подождать длину слова
        setTimeout(() => {
            mediaRecorder.stop();
            audioContext.close();
        }, Math.max(1000, word.length * 150));
    });
};