import { type FC } from 'react'
import { Sort } from './Sort.tsx'
import { SettingsIcon } from '@/shared/icons/SettingsIcon.tsx'

interface WordItem {
  russian: string
  english: string
  status: 'learned' | 'learning' | 'new'
}

const words: WordItem[] = [
  { russian: 'сожалеть', english: 'regret', status: 'learned' },
  { russian: 'подсказка', english: 'hint', status: 'learned' },
  { russian: 'заимствовать', english: 'borrow', status: 'learned' },
  { russian: 'приправа', english: 'seasoning', status: 'learned' },
  { russian: 'ущерб', english: 'damage', status: 'learned' },
  { russian: 'пушистый', english: 'furry', status: 'learning' },
  { russian: 'необработанный', english: 'raw', status: 'learning' },
  { russian: 'нацеленный', english: 'aiming', status: 'new' },
  { russian: 'прогноз', english: 'forecast', status: 'new' },
  { russian: 'слабый', english: 'weak', status: 'new' }
]

export const PersonalDictionary: FC = () => {
  return (
    <article className='w-3/5 min-h-full rounded-[20px] bg-[#303030] p-[20px] m-[20px]'>
      <div className='flex flex-col'>
        <h1 className='text-[20px] text-white font-normal leading-[0.9em]'>
          Мой словарь
        </h1>
        <div className='flex flex-col mt-[15px]'>
          <div className='flex items-center justify-between w-[627px]'>
            <div className='flex items-center gap-[5px]'>
              <SettingsIcon color='white' />
              <span className='text-white text-[16px]'>Выбрать слова</span>
            </div>
            <Sort />
          </div>
          <div className='h-[1px] bg-[#656565] opacity-70'></div>
        </div>

        <span className='text-[#606060] text-[12px] leading-[0.9em] tracking-[-1.1%] mt-[10px] mb-[10px]'>
          У вас 710 слов в словаре
        </span>
        
        <div className='flex flex-col gap-[20px]'>
          {words.map((word, index) => (
            <div key={index} className='flex flex-col gap-[10px]'>
              <div className='flex flex-row gap-[5px] justify-between'>
              <div className='flex items-center gap-[7px]'>
                  <span className='text-white text-[16px]'>{word.english}</span>
                  {word.status === 'learned' && (
                    <svg
                      width='24'
                      height='24'
                      viewBox='0 0 24 24'
                      fill='none'
                      xmlns='http://www.w3.org/2000/svg'
                    >
                      <path
                        d='M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z'
                        stroke='#43A047'
                        strokeWidth='1'
                      />
                      <path
                        d='M8 12L11 15L16 10'
                        stroke='#43A047'
                        strokeWidth='1'
                        strokeLinecap='round'
                        strokeLinejoin='round'
                      />
                    </svg>
                  )}
                  {word.status === 'learning' && (
                    <svg
                      width='24'
                      height='24'
                      viewBox='0 0 24 24'
                      fill='none'
                      xmlns='http://www.w3.org/2000/svg'
                    >
                      <path
                        d='M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z'
                        stroke='#656565'
                        strokeWidth='1'
                      />
                      <circle cx='12' cy='12' r='4' fill='#656565' />
                    </svg>
                  )}
                  {word.status === 'new' && (
                    <svg
                      width='24'
                      height='24'
                      viewBox='0 0 24 24'
                      fill='none'
                      xmlns='http://www.w3.org/2000/svg'
                    >
                      <path
                        d='M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z'
                        stroke='#656565'
                        strokeWidth='1'
                      />
                      <circle cx='12' cy='12' r='4' fill='#656565' />
                    </svg>
                  )}
                </div>
                <div className='h-[1px] bg-[#515151] border-dashed border-[#515151]'></div>
                <span className='text-[#E4E4E4] text-[16px]'>
                  {word.russian}
                </span>
              </div>
            </div>
          ))}
        </div>

        <button className='flex items-center justify-center gap-[10px] px-[247px] py-[10px] border border-[#656565] rounded-[10px]'>
          <span className='text-white text-[16px]'>Показать больше</span>
        </button>

        
      </div>
    </article>
  )
}