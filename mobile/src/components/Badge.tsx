import { Text, View } from 'react-native'

const tones = {
  neutral: { box: 'bg-raised', dot: 'bg-muted', text: 'text-muted' },
  success: { box: 'bg-accent/10', dot: 'bg-accent', text: 'text-accent' },
  danger: { box: 'bg-danger/10', dot: 'bg-danger', text: 'text-danger' },
  warning: { box: 'bg-warning/10', dot: 'bg-warning', text: 'text-warning' },
}

export default function Badge({ label, tone = 'neutral' }: { label: string; tone?: keyof typeof tones }) {
  const style = tones[tone]
  return (
    <View className={`flex-row items-center gap-1.5 self-start rounded-md px-2 py-1 ${style.box}`}>
      <View className={`h-1.5 w-1.5 rounded-full ${style.dot}`} />
      <Text numberOfLines={1} className={`shrink text-xs font-medium ${style.text}`}>
        {label}
      </Text>
    </View>
  )
}
