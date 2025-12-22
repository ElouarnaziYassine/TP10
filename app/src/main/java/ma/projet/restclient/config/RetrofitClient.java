package ma.projet.restclient.config;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.simplexml.SimpleXmlConverterFactory;

public class RetrofitClient {
    private static Retrofit retrofit = null;
    private static String currentFormat = null;
    private static final String BASE_URL = "http://10.0.2.2:8082/";
    
    public static Retrofit getClient(String requestedConverterType) {
        // Vérifier si une instance Retrofit existante peut être réutilisée
        if (retrofit == null || !requestedConverterType.equals(currentFormat)) {
            currentFormat = requestedConverterType;
            Retrofit.Builder builder = new Retrofit.Builder()
                .baseUrl(BASE_URL);
            
            // Ajouter le convertisseur approprié en fonction du type requis
            if ("JSON".equals(requestedConverterType)) {
                builder.addConverterFactory(GsonConverterFactory.create());
            } else if ("XML".equals(requestedConverterType)) {
                builder.addConverterFactory(SimpleXmlConverterFactory.createNonStrict());
            }
            
            retrofit = builder.build();
        }
        return retrofit;
    }
}