# KrishiTech - An Agricultural System

A system where users can view farm guides, join discussions in forums, predict crop prices, get crop recommendation and view real-time weather data with a 5-day forecast.

---

## 📦 Features
- 📚 **Farm Guides** – Learn about various crops and best practices.
- 💬 **Forum Discussions** – Connect with other farmers and enthusiasts.
- 📈 **Price Prediction** – Predict commodity prices based on historical and weather data.
- 🌱 Crop Recommendation – Recommend crop based on historical soil data and weather data of your location.
- 🌦 **Weather Forecast** – Get real-time weather updates.

---

## 🚀 Setup & Configuration

Follow these steps to set up and run the project.

### 1️Clone the Repository
```bash
git clone https://github.com/R-I-T-U/AgricultureSystem.git
```

```bash
cd AgricultureSystem
```
### 2️ Configure Application Properties

This project requires your own database credentials and API keys.

In application.properties file, you need to update:
1. YOUR_DATABASE_NAME
2. YOUR_USER_NAME
3. YOUR_PASSWORD
4. your_api_key

Also, in weather-forecast.js file, you need to update:
1. Your_api_key

Note: Free API key can be gained from https://openweathermap.org/api

### 3️ Build the Project

Make sure you have Java 17+ and Maven installed.

### 4️Run the Application

Once started, open:http://localhost:8080

### 5️ Admin Setup

Since passwords are stored in BCrypt format, you cannot create an admin account by directly inserting credentials into the database.

To create an admin account:
1. Register as a regular user via the application's registration process.
2. Manually update the user's role to ADMIN in the users table of the database. 
3. Once updated, you can log in using the admin credentials through the admin login portal at:
   http://localhost:8080/adminLogin


Tech Stack

    Backend: Spring Boot (Java)
    Frontend: Thymeleaf + JavaScript
    Database: PostgreSQL
    APIs: Weather API & other integrated services