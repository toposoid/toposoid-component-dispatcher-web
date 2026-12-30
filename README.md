# toposoid-component-dispatcher-web
This is a WEB API that works as a microservice within the Toposoid project.
Toposoid is a knowledge base construction platform.(see [Toposoid　Root Project](https://github.com/toposoid/toposoid.git))
This microservice integrates two major microservices. 
One is a microservice that analyzes the predicate argument structure of japanese sentences, 
and the other is a microservice that makes logical inferences.

[![Test And Build](https://github.com/toposoid/toposoid-component-dispatcher-web/actions/workflows/action-main.yml/badge.svg)](https://github.com/toposoid/toposoid-component-dispatcher-web/actions/workflows/action-main.yml)
    
## Requirements
* Docker version 29.4.x, or later
* docker-compose version 5.1.x

### Recommended Environment For Standalone
* Required: at least 16GB of RAM
* Required: 60G or higher　of HDD
* Please understand that since we are dealing with large models such as LLM, the Dockerfile size is large and the required machine SPEC is high.

## Setup For Standalone 
```bssh
docker compose up
```
* It takes more than 20 minutes to pull the Docker image for the first time.

## Usage
- Execute the following on the Docker host.
```bash
# Please refer to the following for information on registering data to try deduction.
# ref. https://github.com/toposoid/toposoid-knowledge-register-web
#for example
TOKEN=$(docker exec -i $(docker ps --format '{{.ID}}\t{{.Image}}' | awk '$2 ~ /toposoid-component-dispatcher-web/ {print $1}') bash -c "cd /app/toposoid-component-dispatcher-web && ./get_test_token.sh") && curl -X POST -H "Content-Type: application/json" -H 'X_TOPOSOID_TRANSVERSAL_STATE: {"userId":"ossuser", "username":"guest", "roleId":0, "csrfToken":"'$TOKEN'"}' -d '{
    "premiseList": [],
    "premiseLogicRelation": [],
    "claimList": [
        {
            "sentence": "これは主張1です。",
            "lang": "ja_JP",
            "extentInfoJson": "{}",
            "isNegativeSentence": false,
            "knowledgeForImages":[],
            "knowledgeForTables": [],
            "knowledgeForDocument": {
              "id": "",
              "filename": "",
              "url": "",
              "titleOfTopPage": ""
            },
            "documentPageReference": {
              "pageNo": -1,
              "references": [],
              "tableOfContents": [],
              "headlines": []                
            }}
    ],
    "claimLogicRelation": [
    ]
}
' http://localhost:9002/registerForManual
```
```bash
TOKEN=$(docker exec -i $(docker ps --format '{{.ID}}\t{{.Image}}' | awk '$2 ~ /toposoid-component-dispatcher-web/ {print $1}') bash -c "cd /app/toposoid-component-dispatcher-web && ./get_test_token.sh") && curl -X POST -H "Content-Type: application/json" -H 'X_TOPOSOID_TRANSVERSAL_STATE: {"userId":"ossuser", "username":"guest", "roleId":0, "csrfToken":"'$TOKEN'"}' -d '{
    "regulation": {
        "knowledgeLeft": {
            "leaf": {
                "premiseList": [],
                "premiseLogicRelation": [],
                "claimList": [],
                "claimLogicRelation": []
            }
        },
        "operator": "",
        "knowledgeRight": {
            "leaf": {
                "premiseList": [],
                "premiseLogicRelation": [],
                "claimList": [
                    {
                        "sentence": "これは主張1です。",
                        "lang": "ja_JP",
                        "extentInfoJson": "{}",
                        "isNegativeSentence": false,
                        "knowledgeForImages":[]
                    }
                ],
                "claimLogicRelation": []
            }
        }
    },
    "hypothesis": {
        "knowledgeLeft": {
            "leaf": {
                "premiseList": [],
                "premiseLogicRelation": [],
                "claimList": [],
                "claimLogicRelation": []
            }
        },
        "operator": "",
        "knowledgeRight": {
            "leaf": {
                "premiseList": [],
                "premiseLogicRelation": [],
                "claimList": [
                    {
                        "sentence": "これは前提1です。",
                        "lang": "ja_JP",
                        "extentInfoJson": "{}",
                        "isNegativeSentence": false,
                        "knowledgeForImages":[]
                    }
                ],
                "claimLogicRelation": []
            }
        }
    }
}' http://localhost:9004/analyzeKnowledgeTree

```

## Output
```json
{
  "analyzedEdges": [
    {
      "source": {
        "status": "TRIVIAL",
        "reasons": [
          {
            "propositionId": "01a2c00e-7648-7264-8ed0-78c66acf5ad0",
            "isNegativeMeaning": false,
            "sentenceId": "01a2c00e-7649-7065-bec6-9daeac1fe356",
            "deductionUnits": [
              "EmbeddingSentenceMatch",
              "EmbeddingSentenceMatch"
            ],
            "featureInfoList": [
              {
                "featureId": "01a2c00e-7649-7065-bec6-9daeac1fe356",
                "featureType": 0,
                "similarity": 1.0000001
              }
            ]
          },
          {
            "propositionId": "01a2c00e-7648-7264-8ed0-78c66acf5ad0",
            "isNegativeMeaning": false,
            "sentenceId": "01a2c00e-7649-7065-bec6-9daeac1fe356",
            "deductionUnits": [
              "ClauseBaseMatch"
            ],
            "featureInfoList": [
              {
                "featureId": "",
                "featureType": 4,
                "similarity": -1
              }
            ]
          }
        ],
        "sentence": "これは主張1です。",
        "assignment": 1,
        "isNegativeSentence": false
      },
      "target": {
        "status": "",
        "reasons": [],
        "sentence": "",
        "assignment": 0,
        "isNegativeSentence": false
      },
      "value": ""
    },
    {
      "source": {
        "status": "TRIVIAL",
        "reasons": [
          {
            "propositionId": "01a2c00e-7648-7264-8ed0-78c66acf5ad0",
            "isNegativeMeaning": false,
            "sentenceId": "01a2c00e-7649-7065-bec6-9daeac1fe356",
            "deductionUnits": [
              "EmbeddingSentenceMatch",
              "EmbeddingSentenceMatch"
            ],
            "featureInfoList": [
              {
                "featureId": "01a2c00e-7649-7065-bec6-9daeac1fe356",
                "featureType": 0,
                "similarity": 0.9359447
              }
            ]
          }
        ],
        "sentence": "これは前提1です。",
        "assignment": 1,
        "isNegativeSentence": false
      },
      "target": {
        "status": "",
        "reasons": [],
        "sentence": "",
        "assignment": 0,
        "isNegativeSentence": false
      },
      "value": ""
    }
  ]
}
```

## Note
* This microservice uses 9004 as the default port.
* If you want to run in a remote environment or a virtual environment, change PRIVATE_IP_ADDRESS in docker-compose.yml according to your environment.

## License
This program is offered under a commercial and under the AGPL license.
For commercial licensing, contact us at https://toposoid.com/contact.  For AGPL licensing, see below.

AGPL licensing:
This program is free software: you can redistribute it and/or modify
it under the terms of the GNU Affero General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU Affero General Public License for more details.

You should have received a copy of the GNU Affero General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.


## Author
* Makoto Kubodera([Linked Ideal LLC.](https://linked-ideal.com/))

Thank you!
