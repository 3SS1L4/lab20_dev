package com.example.lab20.network;

import com.example.lab20.model.Contact;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ContactApi {
    @POST("insertContact.php")
    Call<ApiResponse> uploadContact(@Body Contact contact);

    @GET("getAllContacts.php")
    Call<List<Contact>> fetchAll();

    @GET("searchContact.php")
    Call<List<Contact>> search(@Query("keyword") String query);
}
