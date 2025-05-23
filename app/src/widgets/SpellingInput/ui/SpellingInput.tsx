import {cn} from "@heroui/react";
import {type FC, useCallback, useEffect, useRef, useState} from "react";
import { useNavigate } from 'react-router-dom'
import {NAVIGATION} from "@/const";
import { CloseIcon } from '@/shared/icons'
import { ProgressBar } from '@/shared/ui'
import { useStudy, useTranslate } from '@/shared/hooks'
import type {IStudyScreenSpellingInput} from "@/entities/stores";

interface IScreenProps {
    props: IStudyScreenSpellingInput;
    checkAnswer: (word: string, currentInput: string, nextLetter: string) => Promise<{ status: boolean }>;
    onClose: ()=> void;
}

export const SpellingInput: FC<IScreenProps> = ({props, checkAnswer, onClose}) => {
    const navigate = useNavigate()
    const { translation } = useTranslate()
    const { newScreen } = useStudy()

    const [currentIndex, setCurrentIndex] = useState(0)
    const [userInput, setUserInput] = useState('')
    const [remainingLetters, setRemainingLetters] = useState<Record<string, number>>({...props.words[0].letters})
    const [errorPosition, setErrorPosition] = useState<number | null>(null)
    const [lastErrorChar, setLastErrorChar] = useState<string | null>(null)

    const inputRef = useRef<HTMLInputElement>(null)
    const currentWord = props.words[currentIndex]

    const triggerError = (char: string) => {
        setErrorPosition(userInput.length)
        setLastErrorChar(char)
        setTimeout(() => setErrorPosition(null), 600)
    }

    // Логика обработки ввода
    const handleLetterInput = useCallback(async (char: string) => {
        const lowerChar = char.toLowerCase()

        if (!remainingLetters[lowerChar]) {
            return triggerError(lowerChar);
        }

        const {status} = await checkAnswer(currentWord.word, userInput, lowerChar);
        
        
        if (!status){
            return triggerError(lowerChar);
        };
        setUserInput(prev => prev + lowerChar)
        setRemainingLetters(prev => ({...prev, [lowerChar]: prev[lowerChar] - 1}))
    }, [remainingLetters, userInput, currentWord.word])

    const handleBackspace = useCallback(() => {
        if (!userInput.length) return
        const lastChar = userInput.slice(-1)
        setUserInput(prev => prev.slice(0, -1))
        setRemainingLetters(prev => ({...prev, [lastChar]: prev[lastChar] + 1}))
    }, [userInput])

    useEffect(() => {
        const handleKeyDown = (e: KeyboardEvent) => {
            if (e.key === 'Backspace') handleBackspace()
            else if (/^[a-zA-Z]$/.test(e.key)) handleLetterInput(e.key).then();
        }
        
        window.addEventListener('keydown', handleKeyDown)
        return () => window.removeEventListener('keydown', handleKeyDown)
    }, [handleLetterInput, handleBackspace])

    useEffect(() => {
        setUserInput('')
        setErrorPosition(null)
        setRemainingLetters({...currentWord.letters})
    }, [currentWord])

    useEffect(() => {
        if (Object.values(remainingLetters).every(count => count === 0)) {
            setTimeout(() => {
                if (currentIndex === props.words.length - 1) {
                    newScreen().then();
                } else {
                    setCurrentIndex(prev => prev + 1)
                }
            }, 500)
        }
    }, [remainingLetters])
    
    useEffect(() => {
        if (lastErrorChar) {
            const timer = setTimeout(() => setLastErrorChar(null), 600)
            return () => clearTimeout(timer)
        }
    }, [lastErrorChar])

    const handleClose = () => {
        navigate(NAVIGATION.LK);
        onClose();
    }

    return (
        <div className='pt-[20px] pb-[70px] flex flex-col justify-center items-center'>
            <button
                className='absolute top-6 right-6'
                onClick={handleClose}
                aria-label='Close'
            >
                <CloseIcon size={16} className='text-gray-400 hover:text-white' />
            </button>

            <div className='w-3/4 mx-auto mt-6'>
                <ProgressBar current={currentIndex + 1} total={props.words.length} />
            </div>

            <p className='mt-[30px] mb-[20px] text-center text-[#d1d1d1] text-[16px]'>
                {translation['widget.SpellingInput.instruction']}
            </p>

            <div className='w-[70%] h-[376px] bg-[#3f3f3f] rounded-[20px] flex items-center justify-center'
                style={{
                    animation: 'fadeIn 0.5s ease',
                    opacity: userInput.length === 0 ? 1 : 0.95,
                    transition: 'opacity 0.3s ease'
                }}
            >
                <h3 className='text-white text-2xl font-semibold text-center animate-float'>
                    {currentWord.word}
                </h3>
            </div>

            <div className='flex flex-col items-center mt-8 space-y-6'>
                <div className='flex justify-center mb-4 space-x-2'>
                    {Object.keys(currentWord.letters).map((_, idx) => {
                        const char = userInput[idx] || ''
                        const isError = errorPosition === idx
                        const isFilled = idx < userInput.length
                        
                        return (
                            <div
                                key={idx}
                                className={cn('w-12 h-12 flex items-center justify-center rounded-lg text-2xl font-medium uppercase border-2 transition-all duration-300 border-[#5a5a5a]',
                                        isError ? 'bg-red-500/80 border-red-300 animate-gentleShake' : 
                                        isFilled ? 'bg-green-500/90 border-green-300 scale-[1.05]' : 'bg-[#3f3f3f]/80'
                                )}
                                style={{
                                    transition: 'all 0.3s ease',
                                    ...(isFilled && { animation: 'popIn 0.2s ease' })
                                }}
                            >
                                {char}
                            </div>
                        )
                    })}
                </div>

                <input
                    ref={inputRef}
                    type='text'
                    value={userInput}
                    onChange={() => {}}
                    className='absolute opacity-0 pointer-events-none'
                    autoFocus
                />

                <div className='mt-4 flex flex-wrap justify-center gap-4'>
                    {Object.entries(remainingLetters).map(
                        ([char, count]) => count > 0 && (
                            <button
                                key={char}
                                onClick={() => handleLetterInput(char)}
                                className={cn('relative w-[32px] h-[34px] rounded-[10px] flex items-center justify-center shadow-lg', 
                                    'transition-all duration-200 hover:scale-110 hover:shadow-xl',
                                    'border-2 border-transparent hover:border-white/30',
                                    lastErrorChar === char ? 'animate-pulseError bg-red-500/80' : 'bg-[#3f3f3f]/80'
                                )}
                            >
                                <span className='text-white font-medium uppercase animate-popIn'>{char}</span>
                                <div className='absolute -top-1 -right-1 bg-white rounded-full text-xs font-bold px-1 scale-90 hover:scale-100 transition-transform'>
                                    {count}
                                </div>
                            </button>
                        )
                    )}
                </div>
            </div>
        </div>
    )
}