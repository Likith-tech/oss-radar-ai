package com.opensourceradar.backend.github.client;

import java.util.List;

record GithubPage<T>(List<T> items, String nextUrl) {}
