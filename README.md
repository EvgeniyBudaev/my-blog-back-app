# my-blog-back-app

## Требования
1) Для прогона тестов необходимо наличие Docker

## 📦 Установка и запуск
1) git clone https://github.com/EvgeniyBudaev/my-blog-back-app
2) mvn clean package
3) docker-compose up --build -d

## 🛠 Особенности
1) PostgreSQL свои данные будет хрнаить в корне в директории /[db_data](db_data)
2) Изображения, прикрепляемые к постам будут храниться в корне /[image](image)
3) Remote DEBUG доступен по localhost:8000