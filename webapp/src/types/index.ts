export type GenderMode =
  | 'NULLMODUS'
  | 'GENERISCH_MASKULIN'
  | 'LANGFORM'
  | 'BINNEN_I'
  | 'GLOTTISSCHLAG'
  | 'GENDER_STERN'
  | 'GENDER_DOPPELPUNKT'
  | 'INTELLIGENT'
  | 'NUR_WEIBLICH'
  | 'NUR_MAENNLICH';

export interface GenderModeInfo {
  name: GenderMode;
  displayName: string;
  description: string;
  example: string;
  recommended: boolean;
}

export interface ModelInfo {
  id: string;
  name: string;
  description: string;
}

export interface TransformRequest {
  text: string;
  targetMode: GenderMode;
  context?: string;
  model?: string;
}

export interface NudgeInfo {
  message: string;
  suggestedMode: GenderMode;
  learnMoreUrl: string;
}

export interface TransformResponse {
  originalText: string;
  transformedText: string;
  appliedMode: GenderMode;
  fromCache: boolean;
  processingTimeMs: number;
  nudge: NudgeInfo | null;
}
