/*
 * Copyright 2025 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package api.controllers

import api.utils.IdGenerator
import play.api.mvc.RequestHeader
import play.api.libs.typedmap.TypedKey
import uk.gov.hmrc.http.HeaderCarrier

case class RequestContext(hc: HeaderCarrier, correlationId: String, endpointLogContext: EndpointLogContext) {

  def withCorrelationId(correlationId: String): RequestContext =
    copy(correlationId = correlationId)

}

object RequestContext {

  val CorrelationIdKey: TypedKey[String] = TypedKey[String]("correlationId")

  implicit def fromParts(implicit hc: HeaderCarrier, correlationId: String, endpointLogContext: EndpointLogContext): RequestContext =
    RequestContext(hc, correlationId, endpointLogContext)

  def from(idGenerator: IdGenerator, endpointLogContext: EndpointLogContext)(implicit hc: HeaderCarrier, request: RequestHeader): RequestContext = {
    val correlationId: String = request.attrs.get(CorrelationIdKey).getOrElse(idGenerator.generateCorrelationId)
    RequestContext(hc, correlationId, endpointLogContext)
  }

}

trait RequestContextImplicits {

  given toHeaderCarrier(using ctx: RequestContext): HeaderCarrier = ctx.hc

  given toCorrelationId(using ctx: RequestContext): String = ctx.correlationId

  given toEndpointLogContext(using ctx: RequestContext): EndpointLogContext = ctx.endpointLogContext

}

object RequestContextImplicits extends RequestContextImplicits
