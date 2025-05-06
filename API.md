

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
```json
{
  "*name": "Maria",
  "*email": "maria.gmail.com",
  "*password": "новый пароль",
  "*selectLang": "en"
}
```
### Удаление профиля
DELETE /api/profile/:userId

## Получение перевода текста
GET /api/translate/:selectLang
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
  "account.auth.login": "Авторизация",
  "account.auth.register": "Регистрация",
  "account.auth.forgotPassword": "Забыли пароль?",
  "account.auth.field.name": "Имя",
  "account.auth.field.email": "E-mail",
  "account.auth.field.password": "Пароль",
  "account.auth.button.createAccount": "Создать аккаунт",
  "account.auth.checkbox.agreeTerms": "Нажимая “Создать аккаунт”, вы даете согласие на обработку персональных данных",
  "widget.WordStudyStatus.title": "Статус изучения слов",
  "widget.WordStudyStatus.studiedToday": "Изучено сегодня",
  "widget.WordStudyStatus.totalLearned": "Всего выучили",
  "widget.WordStudyStatus.AvgPacePerDay": "Ср. темп в день",
  "widget.LetsGetStarted.title": "Давайте начнем!",
  "widget.LetsGetStarted.description": "Мы выстроили схему обучения, которая позволит вам быстро и эффективно запоминать новые слова и фразы.",
  "widget.LetsGetStarted.buttons.learnWords": "Учить слова",
  "widget.LetsGetStarted.buttons.repeatWords": "Повторить слова",
  "widget.LetsGetStarted.buttons.findOutMore": "Узнать подробнее",
  "widget.LetsGetStarted.buttons.lastTraining": "Последняя тренировка {{date}}",
  "widget.FindOrAddWord.title": "Найти или добавить слово/фразу",
  "widget.FindOrAddWord.field.word": "Начните писать",
  "widget.FindOrAddWord.resultSearch": "Результаты поиска",
  "widget.FindOrAddWord.addTranslation": "Добавить свой перевод",
  "widget.PersonalDictionary.title": "Мой словарь",
  "widget.PersonalDictionary.selectWord": "Выбрать слова",
  "widget.PersonalDictionary.selectAll": "Выбрать все",
  "widget.PersonalDictionary.wordsCount": "У вас {{count}} слов в словаре",
  "widget.PersonalDictionary.sort.newFirst": "Сначала новые",
  "widget.PersonalDictionary.sort.newLast": "Сначала старые",
  "widget.PersonalDictionary.sort.needRepetition": "Требуют повторения",
  "widget.PersonalDictionary.sort.learned": "Выучены",
  "widget.PersonalDictionary.sort.fromAZ": "От A до Z",
  "widget.PersonalDictionary.sort.fromZA": "От Z до A",
  "widget.PersonalDictionary.showMore": "Показать больше",
  "widget.PersonalDictionary.popup.status.learning": "В процессе изучения",
  "widget.PersonalDictionary.popup.status.stadied": "Слово изучено",
  "widget.PersonalDictionary.popup.delete.confirm": "Вы уверены, что хотите удалить слово {{word}}?",
  "widget.PersonalDictionary.popup.delete.word": "Удалить",
  "widget.PersonalDictionary.popup.examplesUse": "Примеры использования",
  "widget.PersonalDictionary.popup.notExamplesUse": "Нет примеров использования",
  "widget.PersonalDictionary.popup.addExample": "Добавить примеры"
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
      "word": "Life",
      "translation": "Жизнь",
      "state": "learned" //выучено слово
    },
    {
      "word": "Lifebelt",
      "translation": "Спасательный круг",
      "state": "new" //нет в словаре, будет отображаться "+"
    },
    {
      "word": "Lifeblood",
      "translation": "Жизненная основа",
      "state": "study" //добавили в словарь, но не приступили к изучению
    }
  ]
}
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
      "langFrom": "", //родной язык
      "langTo": "", //язык который изучаем
      "status": "new", //"learned" | "learning" | "new"
      "audioId": "" //id audio по которому можно услышать как звучит слово или фраза
      "examples": [""]
    }
  ]
}
```

### 