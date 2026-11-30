package es.ugr.dss.dssshop.api;

import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface OrderApi {
    @POST("api/orders")
    Call<OrderResponse> createOrder(@Header("Authorization") String authorization,
                                    @Body OrderRequest request);
}