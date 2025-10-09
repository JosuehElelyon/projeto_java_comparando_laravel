package com.portfolio.crud.controller.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

/**
 * 🌐 Integração com API Externa - ViaCEP
 * 
 * 📚 O que é ViaCEP?
 * - API pública GRATUITA para consultar endereços por CEP
 * - Retorna: rua, bairro, cidade, estado
 * - URL: https://viacep.com.br/ws/{cep}/json/
 * 
 * ════════════════════════════════════════════════════════════════
 * 💡 COMPARAÇÃO LARAVEL VS SPRING BOOT:
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * LARAVEL (usando Http Client do Laravel 7+):
 * ════════════════════════════════════════════════════════════════
 * use Illuminate\Support\Facades\Http;
 * 
 * Route::get('/api/cep/{cep}', function($cep) {
 *     $response = Http::get("https://viacep.com.br/ws/{$cep}/json/");
 *     return $response->json();
 * });
 * 
 * // Ou com Guzzle (mais antigo):
 * $client = new \GuzzleHttp\Client();
 * $response = $client->get("https://viacep.com.br/ws/{$cep}/json/");
 * $data = json_decode($response->getBody(), true);
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * SPRING BOOT (Este arquivo):
 * ════════════════════════════════════════════════════════════════
 * RestTemplate restTemplate = new RestTemplate();
 * String url = "https://viacep.com.br/ws/" + cep + "/json/";
 * ViaCepResponse response = restTemplate.getForObject(url, ViaCepResponse.class);
 * ════════════════════════════════════════════════════════════════
 * 
 * 🔑 CONCEITOS:
 * 
 * 1️⃣ RestTemplate = Cliente HTTP para consumir APIs
 *    - Laravel: Http::get() ou Guzzle
 *    - Spring Boot: RestTemplate
 * 
 * 2️⃣ @PathVariable = Captura variável da URL
 *    - Laravel: Route::get('/cep/{cep}')
 *    - Spring Boot: @GetMapping("/cep/{cep}") + @PathVariable
 * 
 * 3️⃣ Record para Response = Mapeia JSON automaticamente
 *    - Laravel: $response->json() retorna array
 *    - Spring Boot: Record mapeia JSON para objeto Java
 */
@RestController
@RequestMapping("/api/public")
public class ExternalApiController {
    
    /**
     * 📍 API: Consultar CEP
     * 
     * 🌐 Endpoint: GET /api/public/cep/{cep}
     * 
     * 📥 Parâmetro: CEP (8 dígitos, com ou sem hífen)
     * 
     * 📤 Retorna: Endereço completo do CEP
     * 
     * ════════════════════════════════════════════════════════════════
     * 🧪 TESTE NO NAVEGADOR:
     * ════════════════════════════════════════════════════════════════
     * http://localhost:8080/api/public/cep/01310-100
     * http://localhost:8080/api/public/cep/01310100
     * ════════════════════════════════════════════════════════════════
     * 
     * ════════════════════════════════════════════════════════════════
     * ✅ EXEMPLO DE RESPOSTA:
     * ════════════════════════════════════════════════════════════════
     * {
     *   "cep": "01310-100",
     *   "logradouro": "Avenida Paulista",
     *   "complemento": "até 610 - lado par",
     *   "bairro": "Bela Vista",
     *   "localidade": "São Paulo",
     *   "uf": "SP",
     *   "ibge": "3550308",
     *   "gia": "1004",
     *   "ddd": "11",
     *   "siafi": "7107"
     * }
     * ════════════════════════════════════════════════════════════════
     */
    @GetMapping("/cep/{cep}")
    public ResponseEntity<ViaCepResponse> consultarCep(@PathVariable String cep) {
        // 🧹 Limpar CEP (remover hífen e espaços)
        String cepLimpo = cep.replaceAll("[^0-9]", "");
        
        // ✅ Validar CEP (deve ter 8 dígitos)
        if (cepLimpo.length() != 8) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            // 🌐 1️⃣ Criar cliente HTTP
            RestTemplate restTemplate = new RestTemplate();
            
            // 🌐 2️⃣ Montar URL da API ViaCEP
            String url = "https://viacep.com.br/ws/" + cepLimpo + "/json/";
            
            // 🌐 3️⃣ Fazer requisição GET e mapear resposta
            ViaCepResponse response = restTemplate.getForObject(url, ViaCepResponse.class);
            
            // 🌐 4️⃣ Verificar se CEP foi encontrado
            if (response != null && response.erro() == null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            // ⚠️ Erro ao consultar API externa
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 📦 DTO para resposta da API ViaCEP
     * 
     * 🔑 Record = Classe imutável perfeita para DTOs
     * 
     * ✅ Vantagens:
     * - Mapeia JSON automaticamente
     * - Não precisa criar getters/setters
     * - Código limpo e conciso
     */
    public record ViaCepResponse(
        String cep,
        String logradouro,
        String complemento,
        String bairro,
        String localidade,
        String uf,
        String ibge,
        String gia,
        String ddd,
        String siafi,
        Boolean erro // Se CEP não existe, API retorna {"erro": true}
    ) {
        /**
         * 📍 Método helper: Endereço completo formatado
         * 
         * Exemplo:
         * "Avenida Paulista, Bela Vista - São Paulo/SP"
         */
        public String enderecoCompleto() {
            if (erro != null && erro) {
                return "CEP não encontrado";
            }
            return String.format("%s, %s - %s/%s", 
                logradouro, bairro, localidade, uf);
        }
    }
    
    /**
     * 🎯 API: Buscar múltiplos CEPs
     * 
     * 🌐 Endpoint: GET /api/public/cep/batch?ceps=01310100,04101300
     * 
     * 💡 EXEMPLO AVANÇADO: Buscar vários CEPs de uma vez
     * 
     * Laravel:
     * $ceps = explode(',', $request->ceps);
     * $results = collect($ceps)->map(fn($cep) => Http::get("https://viacep.com.br/ws/{$cep}/json/"));
     * 
     * Spring Boot:
     * @GetMapping("/cep/batch")
     * public List<ViaCepResponse> consultarCeps(@RequestParam String ceps) {
     *     return Arrays.stream(ceps.split(","))
     *         .map(this::consultarCep)
     *         .collect(Collectors.toList());
     * }
     */
}
