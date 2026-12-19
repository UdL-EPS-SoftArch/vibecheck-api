package cat.udl.eps.softarch.demo.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import org.hibernate.validator.constraints.Length;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collection;
import java.util.Locale;

@Entity
@Table(name = "DemoUser") //Avoid collision with system table User
@Data
@EqualsAndHashCode(callSuper = true)
public class User extends UriEntity<String> implements UserDetails {

	public static PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Id
	private String id;

	@NotBlank
	@Length(max = 40)
	@Column(nullable = false, length = 40)
	private String fullName;

	// Nullable for accounts created before community profiles were introduced.
	@ToString.Exclude
	@Column(length = 2)
	private String originCountry;

	@ToString.Exclude
	@Length(max = 100)
	@Column(length = 100)
	private String homeCity;

	private Boolean showOnCommunityMap = false;

	@JsonIgnore
	@AssertTrue(message = "Choose a valid country and home city before sharing your origin")
	public boolean isOriginValid() {
		if (originCountry == null && homeCity == null) {
			return !Boolean.TRUE.equals(showOnCommunityMap);
		}
		return originCountry != null && Locale.getISOCountries(Locale.IsoCountryCode.PART1_ALPHA2).contains(originCountry)
				&& homeCity != null && !homeCity.isBlank() && homeCity.equals(homeCity.strip())
				&& homeCity.codePoints().anyMatch(Character::isLetter)
				&& homeCity.codePoints().noneMatch(Character::isISOControl);
	}

	@NotBlank
	@Email
	@Column(unique = true)
	private String email;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@ToString.Exclude
	@NotBlank
	@Length(min = 8, max = 256)
	private String password;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private boolean admin;

	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	private boolean suspended;

	public void encodePassword() {
		this.password = passwordEncoder.encode(this.password);
	}

	@Override
	public String getUsername() { return id; }

	public void setUsername(String username) { this.id = username; }

	@Override
	@JsonValue(value = false)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return AuthorityUtils.commaSeparatedStringToAuthorityList(admin ? "ROLE_USER,ROLE_ADMIN" : "ROLE_USER");
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return !suspended;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}
