package com.unaerp.mobileparcial.data

/**
 * Dados simulados do treino em formato JSON.
 * Alguns exercícios omitem as chaves opcionais e outros mandam null explícito,
 * para mostrar os dois casos na desserialização.
 */
object MockData {

    const val JSON_EXERCICIOS = """
    [
      { "id": 1, "nome": "Supino reto", "grupo": "peito", "series": 4, "repeticoes": 12,
        "cargaKg": 40.0, "observacao": "Mantenha as escápulas retraídas", "tempo_descanso_seg": 90 },
      { "id": 2, "nome": "Flexão de braço", "grupo": "peito", "series": 3, "repeticoes": 15 },
      { "id": 3, "nome": "Remada curvada", "grupo": "costas", "series": 4, "repeticoes": 10,
        "cargaKg": 30.0, "observacao": "Coluna neutra e puxe até o abdômen", "tempo_descanso_seg": 90 },
      { "id": 4, "nome": "Puxada frontal", "grupo": "costas", "series": 3, "repeticoes": 12,
        "cargaKg": 45.0, "observacao": null, "tempo_descanso_seg": 60 },
      { "id": 5, "nome": "Agachamento livre", "grupo": "pernas", "series": 4, "repeticoes": 12,
        "cargaKg": 60.0, "observacao": "Joelhos alinhados com a ponta dos pés", "tempo_descanso_seg": 120 },
      { "id": 6, "nome": "Leg press 45°", "grupo": "pernas", "series": 4, "repeticoes": 15, "cargaKg": 120.0 },
      { "id": 7, "nome": "Desenvolvimento com halteres", "grupo": "ombros", "series": 4, "repeticoes": 10,
        "cargaKg": 22.5, "tempo_descanso_seg": 60 },
      { "id": 8, "nome": "Prancha abdominal", "grupo": "abdomen", "series": 3, "repeticoes": 1,
        "observacao": "Segure por 45 segundos em cada série", "tempo_descanso_seg": 30 }
    ]
    """
}
