## Тестирование

### ArticleApiTest

1. Создать статью с корректными данными.
```json
{
  "header": "Как Flyway применяет миграции",
  "text": "Flyway выполняет SQL-миграции по порядку и записывает их версии в историю схемы.",
  "authors": ["Анна Смирнова", "Иван Петров"]
}
```
Ожидается `201`, `id` и `publicationDate` в ответе.

### VideoApiTest

1. Создать статью с корректными данными.
```json
{
   "header": "Первый запуск PostgreSQL в Docker",
   "url": "https://example.com/videos/postgres-in-docker.mp4",
   "duration": "PT5M30S"
}
```
Ожидается `201`, `id`  в ответе.

### PodcastApiTest

1. Создать статью с корректными данными.
```json
{
   "header": "Бэкенд для начинающих"
}
```
Ожидается `201`, `id` в ответе.

### EpisodeApiTest

1. Создать статью с корректными данными.
```json
{
   "header": "Зачем нужны миграции базы данных",
   "url": "https://example.com/audio/episode-01.mp3",
   "duration": "PT12M"
}
```
Ожидается `201`, `id` в ответе.