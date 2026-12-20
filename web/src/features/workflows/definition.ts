import type { Operation, Service, Step } from '../../types/api'

export function findOperation(services: Service[], step: Step, kind: 'actions' | 'reactions'): Operation | undefined {
  return services.find((service) => service.name === step.service)?.[kind].find((op) => op.name === step.operation)
}
