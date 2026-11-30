package es.ugr.dss.dssshop.api;

import es.ugr.dss.dssshop.model.AuthInfo;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ProductRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface AdminApi {

    @GET("api/auth/me")
    Call<AuthInfo> me(@Header("Authorization") String authorization);

    @POST("api/products")
    Call<Product> addProduct(@Header("Authorization") String authorization,
                             @Body ProductRequest request);

    @DELETE("api/products/{id}")
    Call<Void> deleteProduct(@Header("Authorization") String authorization,
                             @Path("id") Long id);
}