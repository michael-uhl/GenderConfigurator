import { GenderModeInfo, ModelInfo, TransformRequest, TransformResponse } from '../types';

const API_BASE_URL = '/api/v1';

export async function fetchModes(): Promise<GenderModeInfo[]> {
  const response = await fetch(`${API_BASE_URL}/modes`);
  if (!response.ok) {
    throw new Error('Failed to fetch modes');
  }
  return response.json();
}

export async function fetchModels(): Promise<ModelInfo[]> {
  const response = await fetch(`${API_BASE_URL}/models`);
  if (!response.ok) {
    throw new Error('Failed to fetch models');
  }
  return response.json();
}

export async function transformText(request: TransformRequest): Promise<TransformResponse> {
  const response = await fetch(`${API_BASE_URL}/transform`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    if (response.status === 429) {
      throw new Error('Rate limit erreicht. Bitte warten.');
    }
    throw new Error(`Fehler: ${response.status}`);
  }

  return response.json();
}

export async function healthCheck(): Promise<boolean> {
  try {
    const response = await fetch(`${API_BASE_URL}/health`);
    return response.ok;
  } catch {
    return false;
  }
}
