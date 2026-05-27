## Авторизация
POST /api/auth/login
Request:
```json
{
  "email": "myemail@gmail.com",
  "password": "qwerty",
  "language": "ru" //для локализации сообщения об ошибке, может содержать любую строку (нужна дополнительная проверка, лучше на другом языке, чем сообщение в ошибке что не правильный язык) 
}
```
Response:

```json
{
  "ok": true, 
  "?errorMessage": "" //в случае если false, то причина ошибки по возможности с локализацией 
}
```
А также с ответом вернуть куки, которые дадут пользователю возможность отправлять api из личного кабинета, например:
```raw
Set-Cookie: sessionId=abc123xyz; Path=/; HttpOnly; Max-Age=2147483647; Secure; SameSite=Lax
```

"?" обозначает опциональный ключ, т.е может быть например только 1 ключ со значением

## Регистрация
POST /api/auth/register
Request:

```json
{
  "login": "newuser",
  "email": "myemail@gmail.com",
  "password": "securePassword123",
  "language": "ru" // для локализации сообщения об ошибке, а также если язык мы такой знаем, то устанавливаем его в профиль как selectedLang
}
```
Response:

```json
{
  "ok": true, 
  "?errorMessage": "" //в случае если false, то причина ошибки по возможности с локализацией 
}
```
А также с ответом вернуть куки, которые дадут пользователю возможность отправлять api из личного кабинета, например:
```raw
Set-Cookie: sessionId=abc123xyz; Path=/; HttpOnly; Max-Age=2147483647; Secure; SameSite=Lax
```
Судя по всему мы входим сразу после регистрации, поэтому аналогичное поведение как и при авторизации


## Профиль
### Получение информации
GET /api/profile

```json
{
  "selectedLang": "ru",
  "listLanguages": {
    "ru": "Русский",
    "en": "English"
  },
  "name": "Alexey",
  "email": "ALEXK@gmail.ru",
  "userId": "55486516",
  "avatarUrl": "",
  "lastDateTraining": "11.09.2024"
}
```

### Обновить или загрузить аватарку
POST /api/profile/avatar

### Изменения данных профиля

PUT /api/profile
Request:
```json
{
  "?name": "Maria",
  "?email": "maria.gmail.com",
  "?password": "новый пароль",
  "?selectLang": "en"
}
```
"?" обозначает опциональный ключ, т.е может быть например только 1 ключ со значением

### Удаление профиля
DELETE /api/profile/:userId


## Получение перевода текста
GET /api/translate/:selectLang
Response:
```json
{
  "account.setting": "Настройки аккаунта",
  "account.exit": "Выйти",
  "account.delete": "Удалить аккаунт",
  "account.name": "Имя",
  "account.password": "Пароль",
  "account.email": "E-mail",
  "account.userId": "User ID",
  "account.login": "Войти",
  "account.register": "Создать аккаунт",
  ..../app/src/shared/api/translate/mock.ts
}
```

## Получение статус изученных слов
GET /api/study-status
Response:
```json
{
  "dailyWordGoal": 10, //цель на сегодняшний день
  "learnedWordsCount": 5, //изученных слов сегодя
  "inDictionary": 710, //в словаре
  "totalLearned": 201, //изучено
  "avgPacePerDay": 5 //Средний темп в день
}
```


## Найти или добавить слово/фразу
### Найти слово или фразу
GET /api/words/search?query=Life
Response:
```json
{
  "listWords": [
    {
      "id": 42, //идентификатор слова в словаре, null если отсутствует
      "word": "Life",
      "translation": "Жизнь",
      "state": "learned" //выучено слово
    },
    {
      "id": null,
      "word": "Lifebelt",
      "translation": "Спасательный круг",
      "state": "new" //нет в словаре, будет отображаться "+"
    },
    {
      "id": 43,
      "word": "Lifeblood",
      "translation": "Жизненная основа",
      "state": "study" //добавили в словарь, но не приступили к изучению
    }
  ]
}
// Может содержать несколько элементов с одинаковым word, но разными translation и id
// (если у пользователя есть несколько переводов одного слова)
```

### Изменение статуса из поиска
POST /api/words/add-study?query=Lifebelt
Request
```json
{
  "state": "study"
}
```

### Добавление своего перевода
POST /api/words/add-translate?query=Life&translation=Жизнь


## Мой словарь
### Получение списка
/api/dictionary/list?offset={offset}&limit={limit}&sortBy={sortBy}
Response:

```json
{
  "total": 720, //общее количество слов в словаре для конкретного пользователя
  "dictionary": [
    {
      "id": 123, //идентификатор слова в словаре
      "langFrom": "", //родной язык
      "langTo": "", //язык который изучаем
      "status": "new", //"learned" | "learning" | "new"
      "audioId": "" //id audio по которому можно услышать как звучит слово или фраза
      "examples": [""]
    }
  ]
}
```

### Удаление слова из словаря
DELETE /api/dictionary/word/{wordId}
Response:
```json
{
  "success": true,
  "message": "Слово успешно удалено из словаря"
}
```

### Получение примеров для слова
GET /api/dictionary/word/{wordId}/examples
Response:
```json
{
  "examples": [
    {
      "id": "123",
      "text": "Life is beautiful",
      "translation": "Жизнь прекрасна"
    },
    {
      "id": "124",
      "text": "I love my life",
      "translation": "Я люблю свою жизнь"
    }
  ]
}
```

### Добавление примера для слова
POST /api/dictionary/word/{wordId}/examples
Request:
```json
{
  "text": "Life is beautiful",
  "translation": "Жизнь прекрасна"
}
```
Response:
```json
{
  "id": "123",
  "text": "Life is beautiful",
  "translation": "Жизнь прекрасна"
}
```

### Изменение перевода слова
PUT /api/dictionary/word/{wordId}/translation
Request:
```json
{
  "translation": "Новый перевод"
}
```
Response:
```json
{
  "success": true,
  "word": {
    "word": "Life",
    "translation": "Новый перевод"
  }
}
```

### Получение аудио произношения
GET /api/dictionary/word/{wordId}/audio
Response:
```json
{
  "audio": "data:audio/mp3;base64,SUQzBAAAAAAAI1RTU0UAAAAPAAADTGF2ZjU4Ljc2LjEwMAAAAAAAAAAAAAAA//tQAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAWGluZwAAAA8AAAACAAAFbgC1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1tbW1//////////////////////////////////////////////////////////////////8AAAAATGF2YzU4LjEzAAAAAAAAAAAAAAAAJAQKAAAAAAAAAAAAAAA=",
  "format": "mp3",
  "duration": 1.5
}
```


## Изучение слов

### Получение информации о следующем экране
После нажатия на кнопку "Учить слова" и при завершении урока будет запрашиваться этот api, для того чтоб получать команды, что делать дальше:
- "Add a word to study" - add_word
- "Remember the word" - remember_word
- "Choose an answer option" - choose_answer
- "Spelling input" - spelling_input
- "Listen to the word" - listen_word
- "Make pairs" - make_pairs
- "Главный экран" - "main"
- "Страница с результатом" - "result"

GET /api/study/next-screen
Response:
```json
{
  "screenType": "add_word", // тип экрана: "add_word" | "remember_word" | "choose_answer" | "spelling_input" | "listen_word" | "make_pairs" | "main" | "result"
  "words": [
    {
      "word": "Life",
      "translation": "Жизнь",
      "audio": "data:audio/mp3;base64,..."
    }
  ],
  "requiredWordsCount": 5 // количество слов, которые нужно выбрать
}
```
#### Остальные возможные варианты
```json
{
  "screenType": "remember_word",
  "words" : [
     {
      "word": "Life",
      "audio": "data:audio/mp3;base64,...",
      "translation": "Жизнь"
    },
    {
      "word": "Live",
      "audio": "data:audio/mp3;base64,...",
      "translation": "Жить"
    },
    {
      "word": "Work", 
      "audio": "data:audio/mp3;base64,...",
      "translation": "Работать"
    },
    {
      "word": "Dream",
      "audio": "data:audio/mp3;base64,...",
      "translation": "Мечтать"
    },
    {
      "word": "Think",
      "audio": "data:audio/mp3;base64,...",
      "translation": "Думать"
    }
  ]
}
```
```json
{
  "screenType": "choose_answer",
  "words": [
    {
      "word": "Regret",
      "audio": "data:audio/mp3;base64,...",
      "options": [
        "Заимствовать",
        "Подсказка", 
        "Сожалеть",
        "Добраться",
        "Множество"
      ]
    }
  ]
}
```
```json
{
  "screenType": "spelling_input",
  "words": [
    {
      "word": "Жизнь",
      "letters": {"l": 1, "i": 1, "f": 1, "e": 1}, // буквы и количестве их в ответе
    }
  ]
}
```

```json
{
  "screenType": "listen_word",
  "exercises": [
    {
      "audio": "data:audio/mp3;base64,...",
      "audioId: "1", //некоторое уникальное значение, которое будут строкой, которое будет отправлено при проверки 
      "maxLength": 10 // максимальная длина слова в ответе
    }
    ...
  ]
}
```

```json
{
  "screenType": "make_pairs",
  "pairs": {
    "text": [
      "Life",
      "Live",
      "Work",
      "Dream"
    ],
    "translation": [
      "Жизнь",
      "Жить",
      "Работать",
      "Мечтать"
    ]
  }
}
```

```json
{
  "screenType": "result",
  "motivationalPhrase": ""
}
```
```json
{
  "screenType": "main"
}
```


### "Add a word to study"

#### Отправка выбранных слов для изучения
POST /api/study/add-word/selected
Request:
```json
{
  "selectedWords": [
    {
      "word": "Life",
      "translation": "Жизнь"
    },
    {
      "word": "Live",
      "translation": "Жить"
    },
    {
      "word": "Work", 
      "translation": "Работать"
    },
    {
      "word": "Dream",
      "translation": "Мечтать"
    },
    {
      "word": "Think",
      "translation": "Думать"
    }
  ]
}
```
Response:
```json
{
  "success": true
}
```

#### Получение дополнительного списка слов для добавления
GET /api/study/add-word/next-list
Response:
```json
[
  {
    "word": "Life",
    "translation": "Жизнь",
    "audio": "data:audio/mp3;base64,..."
  },
  {
    "word": "Love",
    "translation": "Любовь",
    "audio": "data:audio/mp3;base64,..."
  },
  ...
]
```


### "Choose an answer option"
#### Отправка выбранных слов для проверки
POST /api/study/choose-answer/check
Request:
```json
{
 "word": "Regret",
  "selectedOptions": "Сожалеть"
}
```
Response:
```json
{
  "success": true, //true если правильно, иначе false
  "correctAnswer: "Сожалеть"
}
```


### "Spelling input"
#### Проверка введенной буквы
POST /api/study/spelling-input/check
Request:
```json
{
  "word": "Жизнь",
  "currentInput": "Li", // текущий ввод пользователя
  "nextLetter": "f"    // следующая буква, которую пользователь пытается ввести
}
```
Response:
```json
{
  "status": true //или false в зависимости от того верно или нет 
}
```


### "Listen to the word"
#### Проверка введенного слова
GET /api/study/listen-word/check
Request:
```json
{
  "audioId": "1",
  "text": "Live"
}
```
Response:
```json
{
  status: true //или false в зависимости от того верно или нет 
}
```


### "Making pairs"
#### Проверка пары
GET /api/study/make-pairs/check
Request:
```json
{
  "word": "Regret",
  "translation": "Сожалеть"
}
```
Response:
```json
{
  status: true //или false в зависимости от того верно или нет 
}
```







## Повторение слов

### Получение информации о следующем экране
После нажатия на кнопку "Повторить слова" и при завершении урока будет запрашиваться этот api, для того чтоб получать команды, что делать дальше:
- "Choose an answer option" - choose_answer
- "Spelling input" - spelling_input
- "Listen to the word" - listen_word
- "Make pairs" - make_pairs
- "Главный экран" - "main"
- "Страница с результатом" - "result"

Аналогичное изучения, за исключением экранов добавления и повторения.

GET /api/study-repeat/next-screen
Response:
```json
{
  "screenType": "choose_answer",
  "words": [
    {
      "word": "Regret",
      "audio": "data:audio/mp3;base64,...",
      "options": [
        "Заимствовать",
        "Подсказка", 
        "Сожалеть",
        "Добраться",
        "Множество"
      ]
    }
  ]
}
```
#### Остальные возможные варианты
```json
{
  "screenType": "spelling_input",
  "words": [
    {
      "word": "Жизнь",
      "letters": {"l": 1, "i": 1, "f": 1, "e": 1}, // буквы и количестве их в ответе
    }
  ]
}
```

```json
{
  "screenType": "listen_word",
  "exercises": [
    {
      "audio": "data:audio/mp3;base64,...",
      "audioId: "1", //некоторое уникальное значение, которое будут строкой, которое будет отправлено при проверки 
      "maxLength": 10 // максимальная длина слова в ответе
    }
    ...
  ]
}
```

```json
{
  "screenType": "make_pairs",
  "pairs": {
    "text": [
      "Life",
      "Live",
      "Work",
      "Dream"
    ],
    "translation": [
      "Жизнь",
      "Жить",
      "Работать",
      "Мечтать"
    ]
  }
}
```

```json
{
  "screenType": "result",
  "motivationalPhrase": ""
}
```
```json
{
  "screenType": "main"
}
```


### "Add a word to study"

#### Отправка выбранных слов для изучения
POST /api/study/add-word/selected
Request:
```json
{
  "selectedWords": [
    {
      "word": "Life",
      "translation": "Жизнь"
    },
    {
      "word": "Live",
      "translation": "Жить"
    },
    {
      "word": "Work", 
      "translation": "Работать"
    },
    {
      "word": "Dream",
      "translation": "Мечтать"
    },
    {
      "word": "Think",
      "translation": "Думать"
    }
  ]
}
```
Response:
```json
{
  "success": true
}
```

#### Получение дополнительного списка слов для добавления
GET /api/study/add-word/next-list
Response:
```json
[
  {
    "word": "Life",
    "translation": "Жизнь",
    "audio": "data:audio/mp3;base64,..."
  },
  {
    "word": "Love",
    "translation": "Любовь",
    "audio": "data:audio/mp3;base64,..."
  },
  ...
]
```


### "Choose an answer option"
#### Отправка выбранных слов для проверки
POST /api/study/choose-answer/check
Request:
```json
{
 "word": "Regret",
  "selectedOptions": "Сожалеть"
}
```
Response:
```json
{
  "success": true, //true если правильно, иначе false
  "correctAnswer: "Сожалеть"
}
```


### "Spelling input"
#### Проверка введенной буквы
POST /api/study/spelling-input/check
Request:
```json
{
  "word": "Жизнь",
  "currentInput": "Li", // текущий ввод пользователя
  "nextLetter": "f"    // следующая буква, которую пользователь пытается ввести
}
```
Response:
```json
{
  "status": true //или false в зависимости от того верно или нет 
}
```


### "Listen to the word"
#### Проверка введенного слова
GET /api/study/listen-word/check
Request:
```json
{
  "audioId": "1",
  "text": "Live"
}
```
Response:
```json
{
  status: true //или false в зависимости от того верно или нет 
}
```


### "Making pairs"
#### Проверка пары
GET /api/study/make-pairs/check
Request:
```json
{
  "word": "Regret",
  "translation": "Сожалеть"
}
```
Response:
```json
{
  status: true //или false в зависимости от того верно или нет 
}
```

