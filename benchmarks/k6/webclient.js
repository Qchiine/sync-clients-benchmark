
import http from 'k6/http';
import { check } from 'k6';

const PORT = __ENV.PORT || '8083';

export const options = {
  scenarios: {
    charge: { executor: 'constant-vus', vus: Number(__ENV.VUS || 10), duration: __ENV.DUREE || '20s', gracefulStop: '10s' },
  },
  summaryTrendStats: ['avg', 'min', 'med', 'p(90)', 'p(95)', 'p(99)', 'max'],
};

export default function () {
  const reponse = http.get('http://localhost:' + PORT + '/api/clients/1/car/webclient');
  check(reponse, { 'http 200': (r) => r.status === 200 });
}
