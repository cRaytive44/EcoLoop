package com.ecoloop.model.shared;

import org.junit.jupiter.api.Test;

import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;

class CurrencyConverterTest {

    private final CurrencyConverter converter = new CurrencyConverter();

    @Test
    void shouldConvertCurrencyToDatabaseCode() {

        Currency currency = Currency.getInstance("EUR");

        String result = converter.convertToDatabaseColumn(currency);

        assertThat(result).isEqualTo("EUR");
    }

    @Test
    void shouldConvertDatabaseCodeToCurrency() {

        Currency result = converter.convertToEntityAttribute("EUR");

        assertThat(result).isEqualTo(Currency.getInstance("EUR"));
    }

    @Test
    void shouldHandleNullCurrency() {

        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }
}
