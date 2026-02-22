# Weather Forecasting Application

## 📌 Overview
A Java-based weather forecasting application that fetches real-time weather data using the OpenWeatherMap API. The application provides current weather conditions and 5-day forecasts for any city worldwide.

## 🚀 Features
- **Current Weather**: Get real-time temperature, humidity, wind speed, and conditions
- **5-Day Forecast**: Hourly forecast for the next 5 days
- **Search History**: View recently searched cities with cached data
- **Weather Emojis**: Visual representation of weather conditions
- **Caching**: 10-minute cache to reduce API calls
- **User-Friendly Interface**: Simple console-based menu system

## 📋 Prerequisites
- Java JDK 8 or higher
- OpenWeatherMap API key (free tier available)
- Internet connection for API calls

## 🔧 Setup Instructions

### 1. Get API Key
1. Visit [OpenWeatherMap](https://openweathermap.org/api)
2. Sign up for a free account
3. Generate your API key

### 2. Configure API Key
Open `WeatherForecastingApplication.java` and replace:
```java
private static final String API_KEY = "YOUR_API_KEY_HERE";