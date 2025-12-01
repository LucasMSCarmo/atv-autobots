# atv-autobots
## Feito Usando
- Java: 21.0.7
- Maven: 3.6.3

# Modelos

## 1. Empresa

### Endpoints
| Método | Rota            | Descrição            |
|--------|-----------------|----------------------|
| POST   | /empresa        | Cria empresa         |
| PUT    | /empresa/{id}   | Atualiza empresa     |

### Payload (POST /empresa)
```json
{
  "razaoSocial": "AutoBots Mecânica e Peças LTDA",
  "nomeFantasia": "AutoBots Center",
  "endereco": {
    "rua": "Avenida Cybertron",
    "numero": "100",
    "bairro": "Setor Industrial",
    "cidade": "São José dos Campos",
    "estado": "SP",
    "codigoPostal": "12200-000",
    "informacoesAdicionais": "Galpão B"
  },
  "telefones": [
    { "ddd": "12", "numero": "991234567" },
    { "ddd": "12", "numero": "39221100" }
  ]
}
```

### Payload (PUT /empresa/{id})
(id informado na rota)
```json
{
  "razaoSocial": "AutoBots Mecânica e Peças LTDA",
  "nomeFantasia": "AutoBots Center",
  "endereco": {
    "rua": "Avenida Cybertron",
    "numero": "100",
    "bairro": "Setor Industrial",
    "cidade": "São José dos Campos",
    "estado": "SP",
    "codigoPostal": "12200-000",
    "informacoesAdicionais": "Galpão B"
  },
  "telefones": [
    { "ddd": "12", "numero": "991234567" },
    { "ddd": "12", "numero": "39221100" }
  ]
}
```

---

## 2. Usuário

### Endpoints
| Método | Rota          | Descrição          |
|--------|---------------|--------------------|
| POST   | /usuario      | Cria usuário       |
| PUT    | /usuario/{id} | Atualiza perfis/nome |

### Payload (POST /usuario)
```json
{
  "nome": "Lucas Martins",
  "nomeSocial": "Lucas",
  "perfis": ["CLIENTE"],
  "endereco": {
    "rua": "Rua dos Desenvolvedores",
    "numero": "404",
    "bairro": "Web",
    "cidade": "São Paulo",
    "estado": "SP",
    "codigoPostal": "01000-000",
    "informacoesAdicionais": "Apartamento 12"
  },
  "telefones": [
    { "ddd": "11", "numero": "998887777" }
  ],
  "emails": [
    { "endereco": "lucas.martins@email.com" }
  ],
  "documentos": [
    {
      "tipo": "CPF",
      "numero": "123.456.789-00",
      "dataEmissao": "2010-05-20"
    },
    {
      "tipo": "RG",
      "numero": "12.345.678-9",
      "dataEmissao": "2008-01-15"
    }
  ]
}
```

### Payload (PUT /usuario/{id})
```json
{
  "nome": "Lucas Martins da Silva",
  "nomeSocial": "Luke",
  "perfis": ["CLIENTE", "FUNCIONARIO"]
}
```

---

## 3. Credenciais

### Endpoints
| Método | Rota                                 | Descrição                          |
|--------|--------------------------------------|------------------------------------|
| POST   | /credencial/senha/usuario/{usuarioId}| Cria credencial senha              |
| PUT    | /credencial/senha/{id}               | Atualiza credencial senha          |
| POST   | /credencial/codigo/usuario/{usuarioId}| Cria credencial código            |
| PUT    | /credencial/codigo/{id}              | Atualiza credencial código         |

### Payload (POST /credencial/senha/usuario/{usuarioId})
```json
{
  "nomeUsuario": "lucas.martins",
  "senha": "MinhaSenhaForte123"
}
```

### Payload (PUT /credencial/senha/{id})
```json
{
  "nomeUsuario": "lucas.admin",
  "senha": "SenhaDeAdmin!@#"
}
```

### Payload (POST /credencial/codigo/usuario/{usuarioId})
```json
{
  "codigo": 7891020304050
}
```

### Payload (PUT /credencial/codigo/{id})
```json
{
  "codigo": 9780201379624
}
```

---

## 4. Venda

### Endpoints
| Método | Rota         | Descrição        |
|--------|--------------|------------------|
| POST   | /venda       | Cria venda       |
| PUT    | /venda/{id}  | Atualiza venda   |

### Payload (POST /venda)
```json
{
  "identificacao": "VND-2023-9988",
  "cliente": { "id": 10 },
  "funcionario": { "id": 2 },
  "veiculo": { "id": 5 },
  "mercadorias": [
    { "id": 1 },
    { "id": 3 }
  ],
  "servicos": [
    { "id": 2 }
  ]
}
```

### Payload (PUT /venda/{id})
```json
{
  "identificacao": "VND-2023-9988-EDIT",
  "mercadorias": [
    { "id": 1 },
    { "id": 4 },
    { "id": 7 }
  ],
  "servicos": [
    { "id": 2 },
    { "id": 5 }
  ]
}
```