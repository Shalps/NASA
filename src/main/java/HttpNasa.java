import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

public class HttpNasa {

    public static ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) {
        try {
            CloseableHttpClient httpClient = createHttpClient();
            HttpGet request = new HttpGet("https://api.nasa.gov/planetary/apod?api_key=04ErehPaqwpTWeAHaPkR8BOLlrcrqEhE2QABwEpd");
            CloseableHttpResponse response = httpClient.execute(request);
            try {
                String json = EntityUtils.toString(response.getEntity());
                NASA nasa = mapper.readValue(json, NASA.class);
                System.out.println(nasa.toString());
                String url = nasa.getUrl();
                System.out.println(url);
                String fileNameFromURL = getFileNameFromURL(url);
                downloadFile(url, fileNameFromURL, httpClient);

            } catch (IOException e) {
                System.out.println(e.getMessage());
            } finally {
                httpClient.close();
                response.close();
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }

    public static CloseableHttpClient createHttpClient() {

        return HttpClientBuilder.create()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(5000)
                        .setSocketTimeout(30000)
                        .build())
                .build();

    }

    public static String getFileNameFromURL(String url) {

        int lastSlashIndex = url.lastIndexOf('/');
        return url.substring(lastSlashIndex + 1);

    }

    public static void downloadFile(String url, String fileName, CloseableHttpClient httpClient) throws IOException {
        HttpGet request = new HttpGet(url);
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            HttpEntity entity = response.getEntity();

            File downloadDir = new File("nasa");
            if (!downloadDir.exists()) {
                downloadDir.mkdirs();
            }

            File newFile = new File(downloadDir, fileName);
            try (InputStream inputStream = entity.getContent();
                 FileOutputStream fileOutputStream = new FileOutputStream(newFile)) {
                byte[] buffer = new byte[2024];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    fileOutputStream.write(buffer, 0, bytesRead);
                }
            }
        }


    }


}
