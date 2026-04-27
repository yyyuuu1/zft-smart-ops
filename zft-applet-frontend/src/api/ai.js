export async function streamHotProductAiAnswer(question, enableThinking, model, onChunk) {
  const response = await fetch('http://localhost:9008/ai/assistant/hot-products/stream', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ question, enableThinking, model })
  })

  if (!response.ok || !response.body) {
    throw new Error(`请求失败: ${response.status}`)
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  while (true) {
    const { done, value } = await reader.read()
    if (done) break

    buffer += decoder.decode(value, { stream: true })
    const lines = buffer.split('\n')
    buffer = lines.pop() || ''

    for (const raw of lines) {
      const line = raw.trimEnd()
      if (!line.startsWith('data:')) continue
      const data = line.slice(5).trimStart()
      if (!data || data === '[DONE]') continue
      onChunk(data)
    }
  }
}
