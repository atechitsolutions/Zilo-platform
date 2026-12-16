package in.bazaar.modules;
import org.springframework.beans.factory.annotation.Value;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import org.springframework.web.client.RestClient;import org.springframework.web.server.ResponseStatusException;import java.util.Map;
@RestController @RequestMapping("/api/v1/ai") public class AiProxyController {
 private final RestClient client; public AiProxyController(RestClient.Builder builder,@Value("${app.ai-url}")String aiUrl){this.client=builder.baseUrl(aiUrl).build();}
 @PostMapping("/listing-description") public Map<?,?> listing(@RequestBody Map<String,Object> payload){return call("/v1/listing-assist",payload);}
 @PostMapping("/price-estimate") public Map<?,?> price(@RequestBody Map<String,Object> payload){return call("/v1/price-estimate",payload);}
 @PostMapping("/fraud-analysis") public Map<?,?> fraud(@RequestBody Map<String,Object> payload){return call("/v1/fraud-assess",payload);}
 @PostMapping("/shopping-assistant") public Map<?,?> shopping(@RequestBody Map<String,Object> payload){return call("/v1/shopping-assistant",payload);}
 private Map<?,?> call(String path,Map<String,Object> payload){try{Map<?,?> response=client.post().uri(path).body(payload).retrieve().body(Map.class);return response==null?Map.of():response;}catch(org.springframework.web.client.HttpStatusCodeException e){throw new ResponseStatusException(e.getStatusCode(),"AI service request failed: "+e.getStatusText());}catch(Exception e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"AI service is unavailable or not configured");}}
}
