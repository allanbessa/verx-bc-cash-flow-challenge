import http from 'k6/http';
import { check } from 'k6';

/**
 * Configuração do teste de carga do serviço de consolidação.
 */
export const options = {

    scenarios: {
        consolidacao: {
            executor: 'constant-arrival-rate',
            rate: 50,
            timeUnit: '1s',
            duration: '60s',
            preAllocatedVUs: 30,
            maxVUs: 100
        }
    },

    thresholds: {
        http_req_failed: ['rate<=0.05'],
        http_req_duration: ['p(95)<=500'],
        dropped_iterations: ['count==0'],
        checks: ['rate>=0.95']
    }
};

const BASE_URL = __ENV.BASE_URL || 'http://host.docker.internal:8082';
const DATA = __ENV.DATA_CONSOLIDACAO || '2026-12-06';

/**
 * Executa a consulta do saldo diário e verifica
 * o sucesso da resposta HTTP.
 */
export default function () {

    const response = http.get(
        `${BASE_URL}/consolidacao/${DATA}`
    );

    check(response, {
        'HTTP 200': (r) => r.status === 200
    });
}