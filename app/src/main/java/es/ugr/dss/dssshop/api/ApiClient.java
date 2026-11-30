package es.ugr.dss.dssshop.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL = "http://10.0.2.2:8080/";

    private static final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    public static ProductApi getProductApi() {
        return retrofit.create(ProductApi.class);
    }

    public static OrderApi getOrderApi() {
        return retrofit.create(OrderApi.class);
    }

    public static AdminApi getAdminApi() {
        return retrofit.create(AdminApi.class);
    }

    public static WarehouseApi getWarehouseApi() {
        return retrofit.create(WarehouseApi.class);
    }
}