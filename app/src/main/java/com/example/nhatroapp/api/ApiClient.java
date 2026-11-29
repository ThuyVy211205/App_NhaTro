package com.example.nhatroapp.api;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * UTILS – ApiClient Retrofit Singleton
 * Hỗ trợ linh hoạt cả Điện Thoại Thật (Wi-Fi IP 192.168.1.31) và Máy Ảo (10.0.2.2).
 */
public class ApiClient {

    private static String currentIp = "192.168.1.31"; // Mặc định IP Wi-Fi hiện tại của máy tính
    private static String baseUrl = "http://192.168.1.31:5000/api/";
    private static Retrofit retrofit = null;

    public static void setIpAddress(String ip) {
        if (ip == null || ip.trim().isEmpty()) return;
        ip = ip.trim();
        if (ip.startsWith("http://") || ip.startsWith("https://")) {
            setBaseUrl(ip);
            return;
        }
        currentIp = ip;
        setBaseUrl("http://" + ip + ":5000/api/");
    }

    public static String getCurrentIp() {
        return currentIp;
    }

    public static void setBaseUrl(String newBaseUrl) {
        if (newBaseUrl == null || newBaseUrl.trim().isEmpty()) return;
        if (!newBaseUrl.endsWith("/")) {
            newBaseUrl += "/";
        }
        baseUrl = newBaseUrl;
        retrofit = null;
    }

    public static String getBaseUrl() {
        return baseUrl;
    }

    public static RoomApiService getApiService() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .writeTimeout(10, TimeUnit.SECONDS)
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit.create(RoomApiService.class);
    }
}
