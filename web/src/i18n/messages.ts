export const en = {
  'nav.workflows': 'Workflows',
  'nav.services': 'Services',
  'nav.android': 'Android app',
  'nav.signOut': 'Sign out',
  'nav.language': 'Language',
  'common.loading': 'Loading…',
  'common.save': 'Save',
  'common.delete': 'Delete',
  'common.remove': 'Remove',
  'common.optional': '{label} (optional)',
  'notFound.title': 'Page not found',
  'notFound.back': 'Go to your workflows',
} as const

export type MessageKey = keyof typeof en

export const fr: Record<MessageKey, string> = {
  'nav.workflows': 'Workflows',
  'nav.services': 'Services',
  'nav.android': 'Application Android',
  'nav.signOut': 'Se déconnecter',
  'nav.language': 'Langue',
  'common.loading': 'Chargement…',
  'common.save': 'Enregistrer',
  'common.delete': 'Supprimer',
  'common.remove': 'Retirer',
  'common.optional': '{label} (facultatif)',
  'notFound.title': 'Page introuvable',
  'notFound.back': 'Retour à vos workflows',
}
