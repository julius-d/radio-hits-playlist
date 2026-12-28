package com.github.juliusd.radiohitsplaylist.source.bundesmux;

import feign.Headers;
import feign.Param;
import feign.RequestLine;

interface BundesmuxClient {

  @RequestLine("GET /_server?id=fa7abb7d-600adce5&args={args}")
  @Headers({
    "User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:133.0) Gecko/20100101 Firefox/133.0",
    "Accept: */*",
    "Accept-Language: de,en-US;q=0.7,en;q=0.3",
    "Sec-Fetch-Dest: empty",
    "Sec-Fetch-Mode: cors",
    "Sec-Fetch-Site: same-origin",
    "Priority: u=1, i",
    "x-server-id: fa7abb7d-600adce5",
    "x-server-instance: server-fn:3"
  })
  String getMetadataHistory(@Param("args") String args);
}
