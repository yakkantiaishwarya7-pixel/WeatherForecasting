package weatherforecasting;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.File;
import java.io.IOException;

/**
 * Weather Forecasting Application
 * Fetches real-time weather data using OpenWeatherMap API
 * Displays current weather and 5-day forecast
 */
public class WeatherForecastingApplication {
    
    // API Configuration - Load from .env file
    private static String API_KEY = null;
    private static final String BASE_URL = "http://api.openweathermap.org/data/2.5/";
    
    // Cache for recently searched cities
    private static Map<String, WeatherData> weatherCache = new HashMap<>();
    private static final long CACHE_DURATION = 10 * 60 * 1000; // 10 minutes
    
    // Static initializer to load API key from .env file
    static {
        loadApiKeyFromEnvFile();
        
        if (API_KEY == null || API_KEY.isEmpty()) {
            System.out.println("========================================");
            System.out.println("❌ ERROR: WEATHER_API_KEY not found in .env file!");
            System.out.println("========================================");
            System.out.println("Please create a .env file in the project root with:");
            System.out.println();
            System.out.println("  WEATHER_API_KEY=your_actual_api_key_here");
            System.out.println();
            System.out.println("========================================");
            System.exit(1);
        }
    }
    
    /**
     * Load API key from .env file
     */
    private static void loadApiKeyFromEnvFile() {
        try {
            File envFile = new File(".env");
            if (envFile.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(envFile));
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    // Skip empty lines and comments
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    // Parse KEY=VALUE format
                    String[] parts = line.split("=", 2);
                    if (parts.length == 2 && parts[0].trim().equals("WEATHER_API_KEY")) {
                        API_KEY = parts[1].trim();
                        break;
                    }
                }
                reader.close();
            } else {
                System.out.println("⚠️  .env file not found. Will check environment variables...");
                // Fallback to environment variable
                API_KEY = System.getenv("WEATHER_API_KEY");
            }
        } catch (IOException e) {
            System.out.println("⚠️  Error reading .env file: " + e.getMessage());
            // Fallback to environment variable
            API_KEY = System.getenv("WEATHER_API_KEY");
        }
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("    WEATHER FORECASTING APPLICATION    ");
        System.out.println("========================================");
        System.out.println("✅ API Key loaded successfully from .env file!");
        
        while (true) {
            printMenu();
            System.out.print("Enter your choice (1-4): ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    getCurrentWeather(scanner);
                    break;
                case "2":
                    getWeatherForecast(scanner);
                    break;
                case "3":
                    viewSearchHistory();
                    break;
                case "4":
                    System.out.println("\nThank you for using Weather Forecasting Application!");
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("\n❌ Invalid choice. Please try again.");
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }
    
    /**
     * Display main menu
     */
    private static void printMenu() {
        System.out.println("\n----------------------------------------");
        System.out.println("MAIN MENU:");
        System.out.println("----------------------------------------");
        System.out.println("1. Get Current Weather");
        System.out.println("2. Get 5-Day Weather Forecast");
        System.out.println("3. View Search History");
        System.out.println("4. Exit");
        System.out.println("----------------------------------------");
    }
    
    /**
     * Get current weather for a city
     */
    private static void getCurrentWeather(Scanner scanner) {
        System.out.print("\nEnter city name: ");
        String city = scanner.nextLine().trim();
        
        if (city.isEmpty()) {
            System.out.println("❌ City name cannot be empty!");
            return;
        }
        
        // Check cache first
        if (weatherCache.containsKey(city)) {
            WeatherData cached = weatherCache.get(city);
            if (System.currentTimeMillis() - cached.timestamp < CACHE_DURATION) {
                System.out.println("\n📋 Showing cached data (less than 10 minutes old):");
                displayCurrentWeather(cached);
                return;
            } else {
                weatherCache.remove(city); // Remove expired cache
            }
        }
        
        try {
            // Build API URL for current weather
            String urlString = BASE_URL + "weather?q=" + city + 
                              "&appid=" + API_KEY + "&units=metric";
            
            // Make API call
            String response = makeApiCall(urlString);
            
            // Parse JSON response
            JSONObject jsonResponse = new JSONObject(response);
            
            // Extract weather data
            WeatherData weatherData = parseCurrentWeather(jsonResponse, city);
            
            // Save to cache
            weatherCache.put(city, weatherData);
            
            // Display weather information
            displayCurrentWeather(weatherData);
            
        } catch (Exception e) {
            System.out.println("❌ Error fetching weather data: " + e.getMessage());
            System.out.println("Possible issues:");
            System.out.println("  - City name is incorrect");
            System.out.println("  - API key is invalid");
            System.out.println("  - No internet connection");
            System.out.println("  - JSON library not added to classpath");
        }
    }
    
    /**
     * Get 5-day weather forecast for a city
     */
    private static void getWeatherForecast(Scanner scanner) {
        System.out.print("\nEnter city name for forecast: ");
        String city = scanner.nextLine().trim();
        
        if (city.isEmpty()) {
            System.out.println("❌ City name cannot be empty!");
            return;
        }
        
        try {
            // Build API URL for forecast
            String urlString = BASE_URL + "forecast?q=" + city + 
                              "&appid=" + API_KEY + "&units=metric&cnt=40";
            
            // Make API call
            String response = makeApiCall(urlString);
            
            // Parse JSON response
            JSONObject jsonResponse = new JSONObject(response);
            
            // Display forecast
            displayWeatherForecast(jsonResponse, city);
            
        } catch (Exception e) {
            System.out.println("❌ Error fetching forecast data: " + e.getMessage());
            System.out.println("Please check city name or try again later.");
        }
    }
    
    /**
     * Make API call to OpenWeatherMap
     */
    private static String makeApiCall(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        
        int responseCode = connection.getResponseCode();
        
        if (responseCode == 200) {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            connection.disconnect();
            
            return response.toString();
        } else if (responseCode == 401) {
            throw new Exception("Invalid API key - check your .env file");
        } else if (responseCode == 404) {
            throw new Exception("City not found");
        } else {
            throw new Exception("API error: " + responseCode);
        }
    }
    
    /**
     * Parse current weather data from JSON
     */
    private static WeatherData parseCurrentWeather(JSONObject json, String city) {
        WeatherData data = new WeatherData();
        data.cityName = city;
        data.timestamp = System.currentTimeMillis();
        
        try {
            // Main weather info
            if (json.has("main")) {
                JSONObject main = json.getJSONObject("main");
                data.temperature = main.optDouble("temp", 0.0);
                data.feelsLike = main.optDouble("feels_like", 0.0);
                data.humidity = main.optInt("humidity", 0);
                data.pressure = main.optInt("pressure", 0);
            }
            
            // Weather description
            if (json.has("weather")) {
                JSONArray weather = json.getJSONArray("weather");
                if (weather.length() > 0) {
                    JSONObject weatherObj = weather.getJSONObject(0);
                    data.weatherMain = weatherObj.optString("main", "Unknown");
                    data.weatherDescription = weatherObj.optString("description", "Unknown");
                    data.icon = weatherObj.optString("icon", "");
                }
            }
            
            // Wind info
            if (json.has("wind")) {
                JSONObject wind = json.getJSONObject("wind");
                data.windSpeed = wind.optDouble("speed", 0.0);
            }
            
            // Clouds
            if (json.has("clouds")) {
                JSONObject clouds = json.getJSONObject("clouds");
                data.cloudiness = clouds.optInt("all", 0);
            }
            
            // System info (sunrise/sunset)
            if (json.has("sys")) {
                JSONObject sys = json.getJSONObject("sys");
                data.sunrise = sys.optLong("sunrise", 0) * 1000;
                data.sunset = sys.optLong("sunset", 0) * 1000;
            }
            
        } catch (Exception e) {
            System.out.println("Warning: Some weather data could not be parsed");
        }
        
        return data;
    }
    
    /**
     * Display current weather information
     */
    private static void displayCurrentWeather(WeatherData data) {
        System.out.println("\n========================================");
        System.out.println("    CURRENT WEATHER IN " + data.cityName.toUpperCase());
        System.out.println("========================================");
        
        // Temperature
        System.out.printf("🌡️ Temperature: %.1f°C (Feels like: %.1f°C)\n", 
                         data.temperature, data.feelsLike);
        
        // Weather condition with emoji
        String weatherEmoji = getWeatherEmoji(data.weatherMain);
        System.out.println(weatherEmoji + " Condition: " + data.weatherDescription);
        
        // Humidity and pressure
        System.out.println("💧 Humidity: " + data.humidity + "%");
        System.out.println("📊 Pressure: " + data.pressure + " hPa");
        
        // Wind
        System.out.println("💨 Wind Speed: " + data.windSpeed + " m/s");
        
        // Clouds
        System.out.println("☁️ Cloudiness: " + data.cloudiness + "%");
        
        // Sunrise/Sunset
        if (data.sunrise > 0) {
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
            System.out.println("🌅 Sunrise: " + timeFormat.format(new Date(data.sunrise)));
            System.out.println("🌇 Sunset: " + timeFormat.format(new Date(data.sunset)));
        }
        
        // Last updated
        System.out.println("\n🕒 Last updated: " + new SimpleDateFormat("dd-MM-yyyy HH:mm:ss")
                          .format(new Date(data.timestamp)));
        System.out.println("========================================");
    }
    
    /**
     * Display 5-day weather forecast
     */
    private static void displayWeatherForecast(JSONObject json, String city) {
        System.out.println("\n========================================");
        System.out.println("    5-DAY FORECAST FOR " + city.toUpperCase());
        System.out.println("========================================");
        
        if (!json.has("list")) {
            System.out.println("No forecast data available.");
            return;
        }
        
        JSONArray list = json.getJSONArray("list");
        String currentDate = "";
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat outputDateFormat = new SimpleDateFormat("EEEE, MMMM d");
        SimpleDateFormat outputTimeFormat = new SimpleDateFormat("hh:mm a");
        
        for (int i = 0; i < list.length(); i++) {
            try {
                JSONObject item = list.getJSONObject(i);
                String dtTxt = item.getString("dt_txt");
                
                Date date = inputFormat.parse(dtTxt);
                String dateStr = outputDateFormat.format(date);
                String timeStr = outputTimeFormat.format(date);
                
                // Print date header if new day
                if (!dateStr.equals(currentDate)) {
                    currentDate = dateStr;
                    System.out.println("\n📅 " + dateStr);
                    System.out.println("----------------------------------------");
                }
                
                // Get weather data
                JSONObject main = item.getJSONObject("main");
                double temp = main.getDouble("temp");
                JSONArray weather = item.getJSONArray("weather");
                String description = weather.getJSONObject(0).getString("description");
                String weatherMain = weather.getJSONObject(0).getString("main");
                
                // Display forecast for this time
                String weatherEmoji = getWeatherEmoji(weatherMain);
                System.out.printf("  %s | %s %.1f°C | %s\n", 
                                 timeStr, weatherEmoji, temp, description);
                
            } catch (Exception e) {
                // Skip problematic entry
            }
        }
        
        System.out.println("\n========================================");
    }
    
    /**
     * View search history (cached cities)
     */
    private static void viewSearchHistory() {
        System.out.println("\n========================================");
        System.out.println("        RECENT SEARCH HISTORY");
        System.out.println("========================================");
        
        if (weatherCache.isEmpty()) {
            System.out.println("No search history available.");
            return;
        }
        
        for (Map.Entry<String, WeatherData> entry : weatherCache.entrySet()) {
            WeatherData data = entry.getValue();
            long age = System.currentTimeMillis() - data.timestamp;
            long minutes = age / (60 * 1000);
            long seconds = (age % (60 * 1000)) / 1000;
            
            System.out.printf("📍 %s - %.1f°C (%s) [%d min %d sec ago]\n",
                             data.cityName, data.temperature, 
                             data.weatherMain, minutes, seconds);
        }
        
        System.out.println("========================================");
    }
    
    /**
     * Get appropriate emoji for weather condition
     */
    private static String getWeatherEmoji(String weatherMain) {
        if (weatherMain == null) return "🌡️";
        
        switch (weatherMain.toLowerCase()) {
            case "clear":
                return "☀️";
            case "clouds":
                return "☁️";
            case "rain":
            case "drizzle":
                return "🌧️";
            case "thunderstorm":
                return "⛈️";
            case "snow":
                return "❄️";
            case "mist":
            case "fog":
            case "haze":
                return "🌫️";
            default:
                return "🌡️";
        }
    }
    
    /**
     * Inner class to store weather data for caching
     */
    static class WeatherData {
        String cityName;
        double temperature;
        double feelsLike;
        int humidity;
        int pressure;
        String weatherMain;
        String weatherDescription;
        String icon;
        double windSpeed;
        int cloudiness;
        long sunrise;
        long sunset;
        long timestamp;
        
        WeatherData() {
            this.cityName = "";
            this.weatherMain = "Unknown";
            this.weatherDescription = "Unknown";
        }
    }
}