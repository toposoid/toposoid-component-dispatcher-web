/*
 * Copyright (C) 2025  Linked Ideal LLC.[https://linked-ideal.com/]
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package controllers


import org.apache.pekko.util.Timeout
import com.ideal.linked.common.DeploymentConverter.conf
import com.ideal.linked.toposoid.common.{TRANSVERSAL_STATE, ToposoidUtils, TransversalState}
import com.ideal.linked.toposoid.knowledgebase.regist.model.{Knowledge, Reference}
import com.ideal.linked.toposoid.protocol.model.frontend.AnalyzedEdges
import com.ideal.linked.toposoid.protocol.model.parser.KnowledgeForParser
import controllers.TestUtilsEx.{getUUID, registerSingleClaim}
import com.ideal.linked.toposoid.test.utils.TestUtils.{uploadImage, uploadTable}
//import io.jvm.uuid.UUID
import org.scalatest.{BeforeAndAfter, BeforeAndAfterAll}
import org.scalatestplus.play.PlaySpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.Play.materializer
import play.api.http.Status.OK
import play.api.libs.json.Json
import play.api.test.Helpers.{POST, contentType, status, _}
import play.api.test._

import scala.concurrent.duration.DurationInt
import com.ideal.linked.toposoid.knowledgebase.regist.model.ImageReference
import com.ideal.linked.toposoid.knowledgebase.regist.model.KnowledgeForImage
import com.ideal.linked.toposoid.knowledgebase.regist.model.TableReference
import com.ideal.linked.toposoid.knowledgebase.regist.model.KnowledgeForTable
import com.ideal.linked.toposoid.protocol.model.frontend.Evidence
import com.ideal.linked.toposoid.common.security.RsaUtils
import com.ideal.linked.toposoid.protocol.model.redis.KeyValueStoreInfo

class HomeControllerSpecEnglish extends PlaySpec with BeforeAndAfter with BeforeAndAfterAll with GuiceOneAppPerSuite with DefaultAwaitTimeout with Injecting{

  val apiToken = "hauApeYNdWgUg4Td0mT38d/TKx1hWX2QdbRc2kXPRi7iYIW9X+SmhnmivFuiPsLNOzaeIDPCpopZaMQE8JCkAA=="
  val transversalStateOnInitialState = TransversalState(userId="ossuser", username="guest", roleId=0, csrfToken = RsaUtils.encrypt("ossuser"+apiToken))
  val transversalState = TransversalState(userId="ossuser", username="guest", roleId=0, csrfToken = apiToken)
  val transversalStateJson = Json.toJson(transversalState).toString

  before {
    ToposoidUtils.callComponent("{}", conf.getString("TOPOSOID_SENTENCE_VECTORDB_ACCESSOR_HOST"), conf.getString("TOPOSOID_SENTENCE_VECTORDB_ACCESSOR_PORT"), "createSchema", transversalState)
    ToposoidUtils.callComponent("{}", conf.getString("TOPOSOID_IMAGE_VECTORDB_ACCESSOR_HOST"), conf.getString("TOPOSOID_IMAGE_VECTORDB_ACCESSOR_PORT"), "createSchema", transversalState)
    TestUtilsEx.deleteNeo4JAllData(transversalState)
    Thread.sleep(1000)
  }

  override def beforeAll(): Unit = {
    val tokenInfo = KeyValueStoreInfo(identifier = transversalState.userId, key = "TOPOSOID_API_TOKEN", value = "")
    val responseJson = ToposoidUtils.callComponent(
      Json.toJson(tokenInfo).toString(),
      conf.getString("TOPOSOID_IN_MEMORY_DB_WEB_HOST"),
      conf.getString("TOPOSOID_IN_MEMORY_DB_WEB_PORT"),
      "getData",
      transversalStateOnInitialState)
    TestUtilsEx.deleteNeo4JAllData(transversalState)
  }

  override def afterAll(): Unit = {
    TestUtilsEx.deleteNeo4JAllData(transversalState)
    val tokenInfo = KeyValueStoreInfo(identifier = transversalState.userId, key = "TOPOSOID_API_TOKEN", value = "")
    val responseJson = ToposoidUtils.callComponent(
      Json.toJson(tokenInfo).toString(),
      conf.getString("TOPOSOID_IN_MEMORY_DB_WEB_HOST"),
      conf.getString("TOPOSOID_IN_MEMORY_DB_WEB_PORT"),
      "removeData",
      transversalState)
  }

  override implicit def defaultAwaitTimeout: Timeout = 600.seconds


  val controller: HomeController = inject[HomeController]
  val lang = "en_US"

  "The specification1(nontrivial)" should {
    "returns an appropriate response" in {

      val json = """{
                   |    "regulation": {
                   |        "operator": "OR",
                   |        "knowledgeLeft": {
                   |            "operator": "OR",
                   |            "knowledgeLeft": {
                   |                "leaf": {
                   |                    "premiseList": [],
                   |                    "premiseLogicRelation": [],
                   |                    "claimList": [
                   |                        {
                   |                            "sentence": "A is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": false,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        },
                   |                        {
                   |                            "sentence": "B is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": false,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        },
                   |                        {
                   |                            "sentence": "C is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": true,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        }
                   |                    ],
                   |                    "claimLogicRelation": [
                   |                        {
                   |                            "operator": "AND",
                   |                            "sourceIndex": 0,
                   |                            "destinationIndex": 1
                   |                        },
                   |                        {
                   |                            "operator": "AND",
                   |                            "sourceIndex": 1,
                   |                            "destinationIndex": 2
                   |                        }
                   |                    ]
                   |                }
                   |            },
                   |            "knowledgeRight": {
                   |                "leaf": {
                   |                    "premiseList": [],
                   |                    "premiseLogicRelation": [],
                   |                    "claimList": [
                   |                        {
                   |                            "sentence": "A is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": false,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        },
                   |                        {
                   |                            "sentence": "B is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": true,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        },
                   |                        {
                   |                            "sentence": "C is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": false,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        }
                   |                    ],
                   |                    "claimLogicRelation": [
                   |                        {
                   |                            "operator": "AND",
                   |                            "sourceIndex": 0,
                   |                            "destinationIndex": 1
                   |                        },
                   |                        {
                   |                            "operator": "AND",
                   |                            "sourceIndex": 1,
                   |                            "destinationIndex": 2
                   |                        }
                   |                    ]
                   |                }
                   |            }
                   |        },
                   |        "knowledgeRight": {
                   |            "leaf": {
                   |                "premiseList": [],
                   |                "premiseLogicRelation": [],
                   |                "claimList": [
                   |                    {
                   |                        "sentence": "A is honest.",
                   |                        "lang": "",
                   |                        "extentInfoJson": "{}",
                   |                        "isNegativeSentence": true,
                   |                        "knowledgeForImages":[],
                   |                        "knowledgeForTables": [],
                   |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                    },
                   |                    {
                   |                        "sentence": "B is honest.",
                   |                        "lang": "",
                   |                        "extentInfoJson": "{}",
                   |                        "isNegativeSentence": false,
                   |                        "knowledgeForImages":[],
                   |                        "knowledgeForTables": [],
                   |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |
                   |                    },
                   |                    {
                   |                        "sentence": "C is honest.",
                   |                        "lang": "",
                   |                        "extentInfoJson": "{}",
                   |                        "isNegativeSentence": false,
                   |                        "knowledgeForImages":[],
                   |                        "knowledgeForTables": [],
                   |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |
                   |                    }
                   |                ],
                   |                "claimLogicRelation": [
                   |                    {
                   |                        "operator": "AND",
                   |                        "sourceIndex": 0,
                   |                        "destinationIndex": 1
                   |                    },
                   |                    {
                   |                        "operator": "AND",
                   |                        "sourceIndex": 1,
                   |                        "destinationIndex": 2
                   |                    }
                   |                ]
                   |            }
                   |        }
                   |    },
                   |    "hypothesis": {
                   |        "operator": "AND",
                   |        "knowledgeLeft": {
                   |            "operator": "AND",
                   |            "knowledgeLeft": {
                   |                "leaf": {
                   |                    "premiseList": [
                   |                        {
                   |                            "sentence": "A is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": false,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        }
                   |                    ],
                   |                    "premiseLogicRelation": [],
                   |                    "claimList": [
                   |                        {
                   |                            "sentence": "C is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": true,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        }
                   |                    ],
                   |                    "claimLogicRelation": []
                   |                }
                   |            },
                   |            "knowledgeRight": {
                   |                "leaf": {
                   |                    "premiseList": [
                   |                        {
                   |                            "sentence": "B is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": false,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        }
                   |                    ],
                   |                    "premiseLogicRelation": [],
                   |                    "claimList": [
                   |                        {
                   |                            "sentence": "A is honest.",
                   |                            "lang": "",
                   |                            "extentInfoJson": "{}",
                   |                            "isNegativeSentence": false,
                   |                            "knowledgeForImages":[],
                   |                            "knowledgeForTables": [],
                   |                            "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                            "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                        }
                   |                    ],
                   |                    "claimLogicRelation": []
                   |                }
                   |            }
                   |        },
                   |        "knowledgeRight": {
                   |            "leaf": {
                   |                "premiseList": [
                   |                    {
                   |                        "sentence": "C is honest.",
                   |                        "lang": "",
                   |                        "extentInfoJson": "{}",
                   |                        "isNegativeSentence": false,
                   |                        "knowledgeForImages":[],
                   |                        "knowledgeForTables": [],
                   |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                    }
                   |                ],
                   |                "premiseLogicRelation": [],
                   |                "claimList": [
                   |                    {
                   |                        "sentence": "B is honest.",
                   |                        "lang": "",
                   |                        "extentInfoJson": "{}",
                   |                        "isNegativeSentence": true,
                   |                        "knowledgeForImages":[],
                   |                        "knowledgeForTables": [],
                   |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
                   |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
                   |                    }
                   |                ],
                   |                "claimLogicRelation": []
                   |            }
                   |        }
                   |    }
                   |}""".stripMargin

      val fr = FakeRequest(POST, "/analyzeKnowledgeTree")
        .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
        .withJsonBody(Json.parse(json))

      val result = call(controller.analyzeKnowledgeTree(), fr)
      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
      val jsonResult = contentAsJson(result).toString()
      val analyzedEdges: AnalyzedEdges = Json.parse(jsonResult).as[AnalyzedEdges]

      analyzedEdges.analyzedEdges.foreach(x => {
        if (!x.source.status.equals("")) {
          assert(x.source.status.equals("OPTIMUM FOUND"))
        }
        if (!x.target.status.equals("")) {
          assert(x.target.status.equals("OPTIMUM FOUND"))
        }
      })

    }
  }

  "The specification2(exact-synonym--match-trivial)" should {
    "returns an appropriate response" in {

      val propositionId1 = java.util.UUID.randomUUID().toString
      val sentenceId1 = java.util.UUID.randomUUID().toString
      val sentenceA = "Life is so comfortable."
      val knowledge1 = Knowledge(sentenceA, "en_US", "{}", false)
      registerSingleClaim(KnowledgeForParser(propositionId1, sentenceId1, knowledge1), transversalState)

      val json =
        """{
          |    "regulation": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "Living is so comfortable.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages":[],
          |                        "knowledgeForTables": [],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    },
          |    "hypothesis": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "Living is so comfortable.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages":[],
          |                        "knowledgeForTables": [],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    }
          |}""".stripMargin

      val fr = FakeRequest(POST, "/analyzeKnowledgeTree")
        .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
        .withJsonBody(Json.parse(json))

      val result = call(controller.analyzeKnowledgeTree(), fr)
      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
      val jsonResult = contentAsJson(result).toString()
      val analyzedEdges: AnalyzedEdges = Json.parse(jsonResult).as[AnalyzedEdges]

      analyzedEdges.analyzedEdges.foreach(x => {
        if (!x.source.status.equals("")) {
          assert(x.source.status.equals("TRIVIAL"))
        }
        if (!x.target.status.equals("")) {
          assert(x.target.status.equals("TRIVIAL"))
        }
        val fr2 = FakeRequest(POST, "/getEvidenceSentenceAndNeighborhood")
          .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
          .withJsonBody(Json.parse(Json.toJson(x.source.reasons).toString))
        val result = call(controller.getEvidenceSentenceAndNeighborhood(), fr2)
        status(result) mustBe OK
        contentType(result) mustBe Some("application/json")
        val jsonResult = contentAsJson(result).toString()
        val evidences =  Json.parse(jsonResult).as[List[Evidence]]
        evidences.foreach(x =>          
          assert(x.sentences.head.equals("Life is so comfortable."))
        )      
      })

    }
  }

  "The specification3(image-vector-match-trivial)" should {
    "returns an appropriate response" in {

    val sentenceA = "There are two cats."
    val referenceA = Reference(url = "", surface = "cats", surfaceIndex = 3, isWholeSentence = false,
      originalUrlOrReference = "http://images.cocodataset.org/val2017/000000039769.jpg")    
    val imageReferenceA = ImageReference(referenceA, x = 11, y = 11, width = 466, height = 310)
    val knowledgeForImageA = KnowledgeForImage(getUUID(), imageReferenceA)       
    val propositionId1 = getUUID()
    val sentenceId1 = getUUID()      
    val knowledge1 = Knowledge(lang=lang, sentence=sentenceA, extentInfoJson = "{}", knowledgeForImages=List(uploadImage(knowledgeForImageA, transversalState)))
    registerSingleClaim(KnowledgeForParser(propositionId1, sentenceId1, knowledge1), transversalState)

    val paraphraseA = "There are two pets."
    val referenceParaA = Reference(url = "", surface = "cats", surfaceIndex = 2, isWholeSentence = false,
      originalUrlOrReference = "http://images.cocodataset.org/val2017/000000039769.jpg")
    val imageReferenceParaA = ImageReference(referenceParaA, x = 11, y = 11, width = 466, height = 310)
    val knowledgeForImageParaA1 = uploadImage(KnowledgeForImage(getUUID(), imageReferenceParaA), transversalState)  
    val knowledgeForImageParaA2 = uploadImage(KnowledgeForImage(getUUID(), imageReferenceParaA), transversalState)  

      val json =
        """{
          |    "regulation": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "There are two pets.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages": [
          |                            {
          |                                "id": "225a0bc8-fabd-4a90-ad04-1247c32dc672",
          |                                "imageReference": {
          |                                    "reference": {
          |                                        "url": "___###REPLACE_URL1###___",
          |                                        "surface": "pets",
          |                                        "surfaceIndex": 3,
          |                                        "isWholeSentence": false,
          |                                        "originalUrlOrReference": "http://images.cocodataset.org/val2017/000000039769.jpg",
          |                                        "metaInformations": []
          |                                    },
          |                                    "x": 11,
          |                                    "y": 11,
          |                                    "width": 466,
          |                                    "height": 310
          |                                }
          |                            }
          |                        ],
          |                        "knowledgeForTables": [],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    },
          |    "hypothesis": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "There are two pets.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages": [
          |                            {
          |                                "id": "225a0bc8-fabd-4a90-ad04-1247c32dc672",
          |                                "imageReference": {
          |                                    "reference": {
          |                                        "url": "___###REPLACE_URL2###___",
          |                                        "surface": "pets",
          |                                        "surfaceIndex": 3,
          |                                        "isWholeSentence": false,
          |                                        "originalUrlOrReference": "http://images.cocodataset.org/val2017/000000039769.jpg",
          |                                        "metaInformations": []
          |                                    },
          |                                    "x": 11,
          |                                    "y": 11,
          |                                    "width": 466,
          |                                    "height": 310
          |                                }
          |                            }
          |                        ],
          |                        "knowledgeForTables": [],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    }
          |}""".replaceAll("___###REPLACE_URL1###___", knowledgeForImageParaA1.imageReference.reference.url).replaceAll("___###REPLACE_URL2###___", knowledgeForImageParaA2.imageReference.reference.url).stripMargin.stripMargin

      val fr = FakeRequest(POST, "/analyzeKnowledgeTree")
        .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
        .withJsonBody(Json.parse(json))

      val result = call(controller.analyzeKnowledgeTree(), fr)
      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
      val jsonResult = contentAsJson(result).toString()
      val analyzedEdges: AnalyzedEdges = Json.parse(jsonResult).as[AnalyzedEdges]

      analyzedEdges.analyzedEdges.foreach(x => {
        if (!x.source.status.equals("")) {
          assert(x.source.status.equals("TRIVIAL"))
        }
        if (!x.target.status.equals("")) {
          assert(x.target.status.equals("TRIVIAL"))
        }
        val fr2 = FakeRequest(POST, "/getEvidenceSentenceAndNeighborhood")
          .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
          .withJsonBody(Json.parse(Json.toJson(x.source.reasons).toString))
        val result = call(controller.getEvidenceSentenceAndNeighborhood(), fr2)
        status(result) mustBe OK
        contentType(result) mustBe Some("application/json")
        val jsonResult = contentAsJson(result).toString()
        val evidences =  Json.parse(jsonResult).as[List[Evidence]]
        evidences.foreach(x =>          
          assert(x.sentences.head.equals("There are two cats."))
          assert(x.images.filterNot(_.equals("")).size > 0 )
        )      

      })

    }
  }

  "The specification4(sentence-match-trivial)" should {
    "returns an appropriate response" in {

      val propositionId1 = java.util.UUID.randomUUID().toString
      val sentenceId1 = java.util.UUID.randomUUID().toString
      val sentenceA = "Based on my many years of experience, the culprit of this incident is likely among us."
      val knowledge1 = Knowledge(sentenceA, lang, "{}", false)
      registerSingleClaim(KnowledgeForParser(propositionId1, sentenceId1, knowledge1), transversalState)

      val json =
        """{
          |    "regulation": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "Based on my many years of experience, the perpetrator of this incident is likely among us.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages":[],
          |                        "knowledgeForTables": [],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    },
          |    "hypothesis": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "Based on my many years of experience, the perpetrator of this incident is likely among us.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages":[],
          |                        "knowledgeForTables": [],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    }
          |}""".stripMargin

      val fr = FakeRequest(POST, "/analyzeKnowledgeTree")
        .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
        .withJsonBody(Json.parse(json))

      val result = call(controller.analyzeKnowledgeTree(), fr)
      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
      val jsonResult = contentAsJson(result).toString()
      val analyzedEdges: AnalyzedEdges = Json.parse(jsonResult).as[AnalyzedEdges]

      analyzedEdges.analyzedEdges.foreach(x => {
        if (!x.source.status.equals("")) {
          assert(x.source.status.equals("TRIVIAL"))
        }
        if (!x.target.status.equals("")) {
          assert(x.target.status.equals("TRIVIAL"))
        }
        val fr2 = FakeRequest(POST, "/getEvidenceSentenceAndNeighborhood")
          .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
          .withJsonBody(Json.parse(Json.toJson(x.source.reasons).toString))
        val result = call(controller.getEvidenceSentenceAndNeighborhood(), fr2)
        status(result) mustBe OK
        contentType(result) mustBe Some("application/json")
        val jsonResult = contentAsJson(result).toString()
        val evidences =  Json.parse(jsonResult).as[List[Evidence]]
        evidences.foreach(x =>          
          assert(x.sentences.head.equals("Based on my many years of experience, the culprit of this incident is likely among us."))          
        )      

      })

    }
  }


  "The specification5(whole-sentence-image-feature-match-trivial)" should {
    "returns an appropriate response" in {

      val sentenceA = "There are two cats."
      val referenceA = Reference(url = "", surface = "", surfaceIndex = -1, isWholeSentence = true,
        originalUrlOrReference = "http://images.cocodataset.org/val2017/000000039769.jpg")
      val imageReferenceA = ImageReference(referenceA, x = 11, y = 11, width = 466, height = 310)
      val knowledgeForImageA = KnowledgeForImage(getUUID(), imageReferenceA)             
      val propositionId1 = getUUID()
      val sentenceId1 = getUUID()
      val knowledge1 = Knowledge(lang=lang, sentence=sentenceA, extentInfoJson = "{}", knowledgeForImages=List(uploadImage(knowledgeForImageA, transversalState)))
      registerSingleClaim(KnowledgeForParser(propositionId1, sentenceId1, knowledge1), transversalState)

      val paraphraseA = "There are cats."
      val referenceParaA = Reference(url = "", surface = "", surfaceIndex = -1, isWholeSentence = true,
        originalUrlOrReference = "http://images.cocodataset.org/val2017/000000039769.jpg")
      val imageReferenceParaA = ImageReference(referenceParaA, x = 11, y = 11, width = 466, height = 310)
      val knowledgeForImageParaA = uploadImage(KnowledgeForImage(getUUID(), imageReferenceParaA), transversalState)  


      val json =
        """{
          |    "regulation": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "There are cats.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages": [
          |                            {
          |                                "id": "225a0bc8-fabd-4a90-ad04-1247c32dc672",
          |                                "imageReference": {
          |                                    "reference": {
          |                                        "url": "___###REPLACE_URL###___",
          |                                        "surface": "",
          |                                        "surfaceIndex": -1,
          |                                        "isWholeSentence": true,
          |                                        "originalUrlOrReference": "http://images.cocodataset.org/val2017/000000039769.jpg",
          |                                        "metaInformations": []
          |                                    },
          |                                    "x": 11,
          |                                    "y": 11,
          |                                    "width": 466,
          |                                    "height": 310
          |                                }
          |                            }
          |                        ],
          |                        "knowledgeForTables": [],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    },
          |    "hypothesis": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "There are cats.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages": [
          |                            {
          |                                "id": "225a0bc8-fabd-4a90-ad04-1247c32dc672",
          |                                "imageReference": {
          |                                    "reference": {
          |                                        "url": "___###REPLACE_URL###___",
          |                                        "surface": "",
          |                                        "surfaceIndex": -1,
          |                                        "isWholeSentence": true,
          |                                        "originalUrlOrReference": "http://images.cocodataset.org/val2017/000000039769.jpg",
          |                                        "metaInformations": []
          |                                    },
          |                                    "x": 11,
          |                                    "y": 11,
          |                                    "width": 466,
          |                                    "height": 310
          |                                }
          |                            }
          |                        ],
          |                        "knowledgeForTables": [],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    }
          |}""".replaceAll("___###REPLACE_URL###___", knowledgeForImageParaA.imageReference.reference.url).stripMargin

      val fr = FakeRequest(POST, "/analyzeKnowledgeTree")
        .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
        .withJsonBody(Json.parse(json))

      val result = call(controller.analyzeKnowledgeTree(), fr)
      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
      val jsonResult = contentAsJson(result).toString()
      val analyzedEdges: AnalyzedEdges = Json.parse(jsonResult).as[AnalyzedEdges]

      analyzedEdges.analyzedEdges.foreach(x => {
        if (!x.source.status.equals("")) {
          assert(x.source.status.equals("TRIVIAL"))
        }
        if (!x.target.status.equals("")) {
          assert(x.target.status.equals("TRIVIAL"))
        }
        val fr2 = FakeRequest(POST, "/getEvidenceSentenceAndNeighborhood")
          .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
          .withJsonBody(Json.parse(Json.toJson(x.source.reasons).toString))
        val result = call(controller.getEvidenceSentenceAndNeighborhood(), fr2)
        status(result) mustBe OK
        contentType(result) mustBe Some("application/json")
        val jsonResult = contentAsJson(result).toString()
        val evidences =  Json.parse(jsonResult).as[List[Evidence]]
        evidences.foreach(x =>          
          assert(x.sentences.head.equals("There are two cats."))
          assert(x.images.filterNot(_.equals("")).size > 0 )
        )      
      })

    }
  }
  "The specification6(table-vector-match-trivial)" should {
    "returns an appropriate response" in {

      val sentenceA = "There is evidence data."
      val referenceA = Reference(url = "", surface = "data", surfaceIndex = 3, isWholeSentence = false,
        originalUrlOrReference = "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0")
      val tableReferenceA = TableReference(referenceA, skipHeaderRows=5, skipRowList=List(),multiHeaderRows=4, sheetNameForExcel= "se0101")
      val knowledgeForTableA = KnowledgeForTable(getUUID(), tableReferenceA)  

      val propositionId1 = getUUID()
      val sentenceId1 = getUUID()      
      val knowledge1 = Knowledge(lang=lang, sentence=sentenceA, extentInfoJson = "{}", knowledgeForTables=List(uploadTable(knowledgeForTableA, transversalState)))
      registerSingleClaim(KnowledgeForParser(propositionId1, sentenceId1, knowledge1), transversalState)

      val paraphraseA = "There is evidence sample."
      val referenceParaA = Reference(url = "", surface = "sample", surfaceIndex = 3, isWholeSentence = false,
        originalUrlOrReference = "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0")  
      val tableReferenceParaA = TableReference(referenceParaA, skipHeaderRows=5, skipRowList=List(),multiHeaderRows=4, sheetNameForExcel= "se0101")
      val knowledgeForTableParaA = uploadTable(KnowledgeForTable(getUUID(), tableReferenceParaA), transversalState)

      val paraphraseB = "There is evidence sample."
      val referenceParaB = Reference(url = "", surface = "sample", surfaceIndex = 3, isWholeSentence = false,
        originalUrlOrReference = "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0")  
      val tableReferenceParaB = TableReference(referenceParaB, skipHeaderRows=5, skipRowList=List(),multiHeaderRows=4, sheetNameForExcel= "se0101")
      val knowledgeForTableParaB = uploadTable(KnowledgeForTable(getUUID(), tableReferenceParaB), transversalState)


      val json =
        """{
          |    "regulation": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "There is evidence sample.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages": [],
          |                        "knowledgeForTables": [
          |                           {
          |                               "id": "___###REPLACE_FEATURE_ID1###___",
          |                               "tableReference": { 
          |                                    "reference": {
          |                                        "url": "___###REPLACE_URL1###___",
          |                                        "surface": "sample",
          |                                        "surfaceIndex": 3,
          |                                        "isWholeSentence": false,
          |                                        "originalUrlOrReference": "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0",
          |                                        "metaInformations": []
          |                                    }
          |                                 },
          |                                "skipHeaderRows": 5, 
          |                                "skipRowList": [],
          |                                "multiHeaderRows": 4, 
          |                                "sheetNameForExcel": "se0101"
          |                           }
          |                                
          |                         ],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    },
          |    "hypothesis": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "There is evidence sample.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages": [],
          |                        "knowledgeForTables": [
          |                           {
          |                               "id": "___###REPLACE_FEATURE_ID2###___",
          |                               "tableReference": { 
          |                                    "reference": {
          |                                        "url": "___###REPLACE_URL2###___",
          |                                        "surface": "sample",
          |                                        "surfaceIndex": 3,
          |                                        "isWholeSentence": false,
          |                                        "originalUrlOrReference": "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0",
          |                                        "metaInformations": []
          |                                    }
          |                                },
          |                                "skipHeaderRows": 5, 
          |                                "skipRowList": [],
          |                                "multiHeaderRows": 4, 
          |                                "sheetNameForExcel": "se0101"
          |                           }
          |                                
          |                         ],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    }
          |}""".replaceAll("___###REPLACE_URL1###___", knowledgeForTableParaA.tableReference.reference.url).replace("___###REPLACE_FEATURE_ID1###___", knowledgeForTableParaA.id).replaceAll("___###REPLACE_URL2###___", knowledgeForTableParaB.tableReference.reference.url).replace("___###REPLACE_FEATURE_ID2###___", knowledgeForTableParaB.id).stripMargin

      val fr = FakeRequest(POST, "/analyzeKnowledgeTree")
        .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
        .withJsonBody(Json.parse(json))

      val result = call(controller.analyzeKnowledgeTree(), fr)
      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
      val jsonResult = contentAsJson(result).toString()
      val analyzedEdges: AnalyzedEdges = Json.parse(jsonResult).as[AnalyzedEdges]

      analyzedEdges.analyzedEdges.foreach(x => {
        if (!x.source.status.equals("")) {
          assert(x.source.status.equals("TRIVIAL"))
        }
        if (!x.target.status.equals("")) {
          assert(x.target.status.equals("TRIVIAL"))
        }
        val fr2 = FakeRequest(POST, "/getEvidenceSentenceAndNeighborhood")
          .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
          .withJsonBody(Json.parse(Json.toJson(x.source.reasons).toString))
        val result = call(controller.getEvidenceSentenceAndNeighborhood(), fr2)
        status(result) mustBe OK
        contentType(result) mustBe Some("application/json")
        val jsonResult = contentAsJson(result).toString()
        val evidences =  Json.parse(jsonResult).as[List[Evidence]]
        evidences.foreach(x =>          
          assert(x.sentences.head.equals("There is evidence data."))
          assert(x.tables.filterNot(_.equals("")).size > 0 )
        )      

      })

    }
  }

  "The specification7(whole-sentence-table-feature-match-trivial)" should {
    "returns an appropriate response" in {

      val sentenceA = "There is evidence data."
      val referenceA = Reference(url = "", surface = "", surfaceIndex = -1, isWholeSentence = true,
        originalUrlOrReference = "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0")
      val tableReferenceA = TableReference(referenceA, skipHeaderRows=5, skipRowList=List(),multiHeaderRows=4, sheetNameForExcel= "se0101")
      val knowledgeForTableA = KnowledgeForTable(getUUID(), tableReferenceA)  

      val propositionId1 = getUUID()
      val sentenceId1 = getUUID()      
      val knowledge1 = Knowledge(lang=lang, sentence=sentenceA, extentInfoJson = "{}", knowledgeForTables=List(uploadTable(knowledgeForTableA, transversalState)))
      registerSingleClaim(KnowledgeForParser(propositionId1, sentenceId1, knowledge1), transversalState)

      val paraphraseA = "There is evidence sample."
      val referenceParaA = Reference(url = "", surface = "", surfaceIndex = -1, isWholeSentence = true,
        originalUrlOrReference = "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0")  
      val tableReferenceParaA = TableReference(referenceParaA, skipHeaderRows=5, skipRowList=List(),multiHeaderRows=4, sheetNameForExcel= "se0101")
      val knowledgeForTableParaA = uploadTable(KnowledgeForTable(getUUID(), tableReferenceParaA), transversalState)

      val paraphraseB = "There is evidence sample."
      val referenceParaB = Reference(url = "", surface = "", surfaceIndex = -1, isWholeSentence = true,
        originalUrlOrReference = "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0")  
      val tableReferenceParaB = TableReference(referenceParaB, skipHeaderRows=5, skipRowList=List(),multiHeaderRows=4, sheetNameForExcel= "se0101")
      val knowledgeForTableParaB = uploadTable(KnowledgeForTable(getUUID(), tableReferenceParaB), transversalState)


      val json =
        """{
          |    "regulation": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "There is evidence sample.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages": [],
          |                        "knowledgeForTables": [
          |                           {
          |                               "id": "___###REPLACE_FEATURE_ID1###___",
          |                               "tableReference": { 
          |                                    "reference": {
          |                                        "url": "___###REPLACE_URL1###___",
          |                                        "surface": "",
          |                                        "surfaceIndex": -1,
          |                                        "isWholeSentence": true,
          |                                        "originalUrlOrReference": "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0",
          |                                        "metaInformations": []
          |                                    }
          |                                 },
          |                                "skipHeaderRows": 5, 
          |                                "skipRowList": [],
          |                                "multiHeaderRows": 4, 
          |                                "sheetNameForExcel": "se0101"
          |                           }
          |                                
          |                         ],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    },
          |    "hypothesis": {
          |        "knowledgeLeft": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [],
          |                "claimLogicRelation": []
          |            }
          |        },
          |        "operator": "",
          |        "knowledgeRight": {
          |            "leaf": {
          |                "premiseList": [],
          |                "premiseLogicRelation": [],
          |                "claimList": [
          |                    {
          |                        "sentence": "There is evidence sample.",
          |                        "lang": "",
          |                        "extentInfoJson": "{}",
          |                        "isNegativeSentence": false,
          |                        "knowledgeForImages": [],
          |                        "knowledgeForTables": [
          |                           {
          |                               "id": "___###REPLACE_FEATURE_ID2###___",
          |                               "tableReference": { 
          |                                    "reference": {
          |                                        "url": "___###REPLACE_URL2###___",
          |                                        "surface": "",
          |                                        "surfaceIndex": -1,
          |                                        "isWholeSentence": true,
          |                                        "originalUrlOrReference": "https://www.e-stat.go.jp/stat-search/file-download?statInfId=000001086170&fileKind=0",
          |                                        "metaInformations": []
          |                                    }
          |                                },
          |                                "skipHeaderRows": 5, 
          |                                "skipRowList": [],
          |                                "multiHeaderRows": 4, 
          |                                "sheetNameForExcel": "se0101"
          |                           }
          |                                
          |                         ],
          |                        "knowledgeForDocument": {"id":"", "filename":"", "url":"", "titleOfTopPage": ""},
          |                        "documentPageReference": {"pageNo":-1, "references":[], "tableOfContents":[], "headlines":[]}
          |                    }
          |                ],
          |                "claimLogicRelation": []
          |            }
          |        }
          |    }
          |}""".replaceAll("___###REPLACE_URL1###___", knowledgeForTableParaA.tableReference.reference.url).replace("___###REPLACE_FEATURE_ID1###___", knowledgeForTableParaA.id).replaceAll("___###REPLACE_URL2###___", knowledgeForTableParaB.tableReference.reference.url).replace("___###REPLACE_FEATURE_ID2###___", knowledgeForTableParaB.id).stripMargin

      val fr = FakeRequest(POST, "/analyzeKnowledgeTree")
        .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
        .withJsonBody(Json.parse(json))

      val result = call(controller.analyzeKnowledgeTree(), fr)
      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
      val jsonResult = contentAsJson(result).toString()
      val analyzedEdges: AnalyzedEdges = Json.parse(jsonResult).as[AnalyzedEdges]

      analyzedEdges.analyzedEdges.foreach(x => {
        if (!x.source.status.equals("")) {
          assert(x.source.status.equals("TRIVIAL"))
        }
        if (!x.target.status.equals("")) {
          assert(x.target.status.equals("TRIVIAL"))
        }
        val fr2 = FakeRequest(POST, "/getEvidenceSentenceAndNeighborhood")
          .withHeaders("Content-type" -> "application/json", TRANSVERSAL_STATE.str -> transversalStateJson)
          .withJsonBody(Json.parse(Json.toJson(x.source.reasons).toString))
        val result = call(controller.getEvidenceSentenceAndNeighborhood(), fr2)
        status(result) mustBe OK
        contentType(result) mustBe Some("application/json")
        val jsonResult = contentAsJson(result).toString()
        val evidences =  Json.parse(jsonResult).as[List[Evidence]]
        evidences.foreach(x =>          
          assert(x.sentences.head.equals("There is evidence data."))
          assert(x.tables.filterNot(_.equals("")).size > 0 )
        )      
      })

    }
  }

}

