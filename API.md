## Профиль
### Получение информации
GET /api/profile

```json
{
  "selectLang": "ru",
  "listLanguages": {
    "ru": "Русский",
    "en": "English"
  },
  "name": "Alexey",
  "email": "ALEXK@gmail.ru",
  "userId": "55486516",
  "avatarUrl": "",
  "lastTraining": "11.09.2024"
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
  "widget.HelloUser.title": "Hello, {{name}}",
  "widget.HelloUser.description": "How are you doing today?",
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